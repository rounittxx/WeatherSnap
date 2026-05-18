package com.weathersnap

import app.cash.turbine.test
import com.weathersnap.domain.model.City
import com.weathersnap.domain.model.Weather
import com.weathersnap.domain.repository.DraftRepository
import com.weathersnap.domain.usecase.GetWeatherUseCase
import com.weathersnap.domain.usecase.SearchCitiesUseCase
import com.weathersnap.presentation.weather.CitySuggestionsState
import com.weathersnap.presentation.weather.WeatherUiState
import com.weathersnap.presentation.weather.WeatherViewModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var searchCitiesUseCase: SearchCitiesUseCase
    private lateinit var getWeatherUseCase: GetWeatherUseCase
    private lateinit var draftRepository: DraftRepository
    private lateinit var viewModel: WeatherViewModel

    private val mockCity = City(
        id = 1L,
        name = "London",
        latitude = 51.51,
        longitude = -0.12,
        country = "United Kingdom",
        countryCode = "GB",
    )

    private val mockWeather = Weather(
        city = mockCity,
        temperature = 15.0,
        weatherCode = 1,
        condition = "Mainly Clear",
        humidity = 65,
        windSpeed = 12.0,
        pressure = 1013.0,
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        searchCitiesUseCase = mockk()
        getWeatherUseCase = mockk()
        draftRepository = mockk(relaxed = true)
        viewModel = WeatherViewModel(searchCitiesUseCase, getWeatherUseCase, draftRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial weather state is Idle`() = runTest {
        viewModel.weatherState.test {
            assertEquals(WeatherUiState.Idle, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `initial suggestions state is Idle`() = runTest {
        viewModel.suggestionsState.test {
            assertEquals(CitySuggestionsState.Idle, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `search query under 2 chars does not expand suggestions`() = runTest {
        viewModel.onSearchQueryChanged("L")
        advanceUntilIdle()

        assertFalse(viewModel.isSuggestionsExpanded.value)
    }

    @Test
    fun `selecting a city fetches weather successfully`() = runTest {
        coEvery { getWeatherUseCase(mockCity) } returns Result.success(mockWeather)

        viewModel.onCitySelected(mockCity)
        advanceUntilIdle()

        val state = viewModel.weatherState.value
        assertTrue(state is WeatherUiState.Success)
        assertEquals(mockWeather, (state as WeatherUiState.Success).weather)
    }

    @Test
    fun `weather fetch failure produces Error state`() = runTest {
        val errorMessage = "Network error"
        coEvery { getWeatherUseCase(mockCity) } returns Result.failure(Exception(errorMessage))

        viewModel.onCitySelected(mockCity)
        advanceUntilIdle()

        val state = viewModel.weatherState.value
        assertTrue(state is WeatherUiState.Error)
        assertEquals(errorMessage, (state as WeatherUiState.Error).message)
    }

    @Test
    fun `onCreateReportClicked emits draftId after seeding draft`() = runTest {
        coEvery { getWeatherUseCase(mockCity) } returns Result.success(mockWeather)
        viewModel.onCitySelected(mockCity)
        advanceUntilIdle()

        viewModel.navigateToCreate.test {
            viewModel.onCreateReportClicked()
            advanceUntilIdle()
            val draftId = awaitItem()
            assertTrue(draftId.isNotEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `clearing query collapses suggestions`() = runTest {
        viewModel.onSearchQueryChanged("")
        assertFalse(viewModel.isSuggestionsExpanded.value)
    }

    @Test
    fun `dismissing suggestions collapses dropdown`() = runTest {
        viewModel.onSuggestionsDismissed()
        assertFalse(viewModel.isSuggestionsExpanded.value)
    }
}
