package com.weathersnap.presentation.weather

import com.weathersnap.domain.model.City
import com.weathersnap.domain.model.Weather

/**
 * Sealed UI state hierarchy for the Weather screen.
 */
sealed class WeatherUiState {
    object Idle : WeatherUiState()
    object Loading : WeatherUiState()
    data class Success(val weather: Weather) : WeatherUiState()
    data class Error(val message: String) : WeatherUiState()
}

/**
 * Sealed UI state for city autocomplete suggestions.
 */
sealed class CitySuggestionsState {
    object Idle : CitySuggestionsState()
    object Loading : CitySuggestionsState()
    data class Success(val cities: List<City>) : CitySuggestionsState()
    data class Error(val message: String) : CitySuggestionsState()
}
