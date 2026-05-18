package com.weathersnap.data.repository

import com.weathersnap.data.remote.api.GeocodingApiService
import com.weathersnap.data.remote.api.WeatherApiService
import com.weathersnap.data.remote.dto.CityDto
import com.weathersnap.domain.model.City
import com.weathersnap.domain.model.Weather
import com.weathersnap.domain.model.WeatherConditionMapper
import com.weathersnap.domain.repository.WeatherRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of [WeatherRepository].
 * Handles city search with in-memory caching and weather fetching.
 */
@Singleton
class WeatherRepositoryImpl @Inject constructor(
    private val geocodingApi: GeocodingApiService,
    private val weatherApi: WeatherApiService,
) : WeatherRepository {

    // In-memory cache for city suggestions to reduce redundant API calls
    private val cityCache = mutableMapOf<String, List<City>>()

    override suspend fun searchCities(query: String): Result<List<City>> = withContext(Dispatchers.IO) {
        val cacheKey = query.lowercase().trim()

        // Return cached result if available
        cityCache[cacheKey]?.let { cached ->
            return@withContext Result.success(cached)
        }

        runCatching {
            val response = geocodingApi.searchCities(query)
            val cities = response.results?.map { it.toDomain() } ?: emptyList()
            cityCache[cacheKey] = cities
            cities
        }
    }

    override suspend fun getWeather(latitude: Double, longitude: Double, city: City): Result<Weather> =
        withContext(Dispatchers.IO) {
            runCatching {
                val response = weatherApi.getWeather(latitude, longitude)
                val current = checkNotNull(response.current) { "Missing current weather data" }
                Weather(
                    city = city,
                    temperature = current.temperature,
                    weatherCode = current.weatherCode,
                    condition = WeatherConditionMapper.getCondition(current.weatherCode),
                    humidity = current.humidity,
                    windSpeed = current.windSpeed,
                    pressure = current.pressure,
                )
            }
        }

    private fun CityDto.toDomain(): City = City(
        id = id,
        name = name,
        latitude = latitude,
        longitude = longitude,
        country = country ?: "",
        countryCode = countryCode ?: "",
        admin1 = admin1,
    )
}
