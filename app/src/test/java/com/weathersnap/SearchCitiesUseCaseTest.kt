package com.weathersnap

import com.weathersnap.domain.model.City
import com.weathersnap.domain.usecase.SearchCitiesUseCase
import com.weathersnap.domain.repository.WeatherRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchCitiesUseCaseTest {

    private lateinit var repository: WeatherRepository
    private lateinit var useCase: SearchCitiesUseCase

    @Before
    fun setUp() {
        repository = mockk()
        useCase = SearchCitiesUseCase(repository)
    }

    @Test
    fun `returns empty list for short query without calling repository`() = runTest {
        val result = useCase("L")

        assertTrue(result.isSuccess)
        assertEquals(emptyList<City>(), result.getOrNull())
        coVerify(exactly = 0) { repository.searchCities(any()) }
    }

    @Test
    fun `returns empty list for empty query`() = runTest {
        val result = useCase("")

        assertTrue(result.isSuccess)
        assertEquals(emptyList<City>(), result.getOrNull())
    }

    @Test
    fun `calls repository for query with 2+ chars`() = runTest {
        val mockCities = listOf(
            City(1L, "London", 51.51, -0.12, "United Kingdom", "GB")
        )
        coEvery { repository.searchCities("Lo") } returns Result.success(mockCities)

        val result = useCase("Lo")

        assertTrue(result.isSuccess)
        assertEquals(mockCities, result.getOrNull())
        coVerify(exactly = 1) { repository.searchCities("Lo") }
    }

    @Test
    fun `trims query before passing to repository`() = runTest {
        val mockCities = emptyList<City>()
        coEvery { repository.searchCities("London") } returns Result.success(mockCities)

        val result = useCase("  London  ")

        coVerify { repository.searchCities("London") }
    }

    @Test
    fun `propagates repository failure`() = runTest {
        coEvery { repository.searchCities("err") } returns Result.failure(Exception("Network error"))

        val result = useCase("err")

        assertTrue(result.isFailure)
    }
}
