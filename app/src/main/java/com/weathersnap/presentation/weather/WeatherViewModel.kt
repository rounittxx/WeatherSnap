package com.weathersnap.presentation.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weathersnap.domain.model.City
import com.weathersnap.domain.model.Weather
import com.weathersnap.domain.repository.DraftRepository
import com.weathersnap.domain.usecase.GetWeatherUseCase
import com.weathersnap.domain.usecase.SearchCitiesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@OptIn(FlowPreview::class)
@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val searchCitiesUseCase: SearchCitiesUseCase,
    private val getWeatherUseCase: GetWeatherUseCase,
    private val draftRepository: DraftRepository,
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _suggestionsState = MutableStateFlow<CitySuggestionsState>(CitySuggestionsState.Idle)
    val suggestionsState: StateFlow<CitySuggestionsState> = _suggestionsState.asStateFlow()

    private val _weatherState = MutableStateFlow<WeatherUiState>(WeatherUiState.Idle)
    val weatherState: StateFlow<WeatherUiState> = _weatherState.asStateFlow()

    private val _selectedCity = MutableStateFlow<City?>(null)
    val selectedCity: StateFlow<City?> = _selectedCity.asStateFlow()

    private val _isSuggestionsExpanded = MutableStateFlow(false)
    val isSuggestionsExpanded: StateFlow<Boolean> = _isSuggestionsExpanded.asStateFlow()

    /** One-shot event emitted when the draft is ready and navigation can proceed. */
    private val _navigateToCreate = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val navigateToCreate: SharedFlow<String> = _navigateToCreate.asSharedFlow()

    private var searchJob: Job? = null

    init {
        // Debounced city search triggered by query changes
        _searchQuery
            .debounce(400)
            .distinctUntilChanged()
            .filter { it.length >= 2 }
            .onEach { query -> searchCities(query) }
            .launchIn(viewModelScope)
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.update { query }
        if (query.length < 2) {
            _suggestionsState.update { CitySuggestionsState.Idle }
            _isSuggestionsExpanded.update { false }
        } else {
            _suggestionsState.update { CitySuggestionsState.Loading }
        }
    }

    fun onCitySelected(city: City) {
        _selectedCity.update { city }
        _searchQuery.update { "${city.name}, ${city.country}" }
        _isSuggestionsExpanded.update { false }
        _suggestionsState.update { CitySuggestionsState.Idle }
        fetchWeather(city)
    }

    fun onSuggestionsDismissed() {
        _isSuggestionsExpanded.update { false }
    }

    /**
     * Seeds the draft in Room with the current weather snapshot, then emits
     * the draftId so the UI can navigate. This ensures CreateReportViewModel
     * can restore the weather even after process death.
     */
    fun onCreateReportClicked() {
        val weather = (_weatherState.value as? WeatherUiState.Success)?.weather ?: return
        viewModelScope.launch {
            val draftId = UUID.randomUUID().toString()
            draftRepository.saveDraft(
                draftId = draftId,
                weather = weather,
                imageUri = null,
                notes = "",
                originalSize = 0L,
                compressedSize = 0L,
            )
            _navigateToCreate.emit(draftId)
        }
    }

    private fun searchCities(query: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _suggestionsState.update { CitySuggestionsState.Loading }
            searchCitiesUseCase(query)
                .onSuccess { cities ->
                    _suggestionsState.update {
                        CitySuggestionsState.Success(cities)
                    }
                    _isSuggestionsExpanded.update { cities.isNotEmpty() }
                }
                .onFailure { error ->
                    _suggestionsState.update {
                        CitySuggestionsState.Error(error.message ?: "Search failed")
                    }
                    _isSuggestionsExpanded.update { false }
                }
        }
    }

    private fun fetchWeather(city: City) {
        viewModelScope.launch {
            _weatherState.update { WeatherUiState.Loading }
            getWeatherUseCase(city)
                .onSuccess { weather ->
                    _weatherState.update { WeatherUiState.Success(weather) }
                }
                .onFailure { error ->
                    _weatherState.update {
                        WeatherUiState.Error(error.message ?: "Failed to fetch weather")
                    }
                }
        }
    }
}
