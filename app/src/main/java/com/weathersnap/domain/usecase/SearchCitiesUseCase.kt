package com.weathersnap.domain.usecase

import com.weathersnap.domain.model.City
import com.weathersnap.domain.repository.WeatherRepository
import javax.inject.Inject

/**
 * Use case for searching cities by query string.
 * Validates input length before making network call.
 */
class SearchCitiesUseCase @Inject constructor(
    private val repository: WeatherRepository,
) {
    suspend operator fun invoke(query: String): Result<List<City>> {
        if (query.length < 2) {
            return Result.success(emptyList())
        }
        return repository.searchCities(query.trim())
    }
}
