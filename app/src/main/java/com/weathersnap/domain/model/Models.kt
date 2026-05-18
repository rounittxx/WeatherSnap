package com.weathersnap.domain.model

/**
 * Domain model representing a city result from geocoding API.
 */
data class City(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String,
    val countryCode: String,
    val admin1: String? = null,
)

/**
 * Domain model for current weather information.
 */
data class Weather(
    val city: City,
    val temperature: Double,       // °C
    val weatherCode: Int,          // WMO weather code
    val condition: String,         // Human-readable condition
    val humidity: Int,             // %
    val windSpeed: Double,         // km/h
    val pressure: Double,          // hPa
    val fetchedAt: Long = System.currentTimeMillis(),
)

/**
 * Domain model for a saved weather report.
 */
data class WeatherReport(
    val id: Long = 0,
    val cityName: String,
    val latitude: Double,
    val longitude: Double,
    val temperature: Double,
    val condition: String,
    val humidity: Int,
    val windSpeed: Double,
    val pressure: Double,
    val weatherCode: Int,
    val notes: String,
    val originalImagePath: String?,
    val compressedImagePath: String?,
    val originalImageSize: Long,
    val compressedImageSize: Long,
    val savedAt: Long,
)

/**
 * Domain model for a draft report (in-progress, not yet saved).
 */
data class DraftReport(
    val id: String,                 // Unique UUID for this draft session
    val weather: Weather?,
    val imageUri: String?,
    val notes: String,
    val originalImageSize: Long,
    val compressedImageSize: Long,
    val lastUpdatedAt: Long = System.currentTimeMillis(),
)
