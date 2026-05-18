package com.weathersnap.domain.usecase

import com.weathersnap.domain.model.City
import com.weathersnap.domain.model.Weather
import com.weathersnap.domain.repository.WeatherRepository
import javax.inject.Inject

/**
 * Use case for fetching weather for a selected city.
 */
class GetWeatherUseCase @Inject constructor(
    private val repository: WeatherRepository,
) {
    suspend operator fun invoke(city: City): Result<Weather> {
        return repository.getWeather(city.latitude, city.longitude, city)
    }
}
