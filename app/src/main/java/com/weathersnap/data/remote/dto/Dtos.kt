package com.weathersnap.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO for geocoding API response from Open-Meteo.
 */
data class GeocodingResponseDto(
    @SerializedName("results") val results: List<CityDto>? = null,
)

data class CityDto(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("country") val country: String? = null,
    @SerializedName("country_code") val countryCode: String? = null,
    @SerializedName("admin1") val admin1: String? = null,
)

/**
 * DTO for weather forecast API response.
 */
data class WeatherResponseDto(
    @SerializedName("current") val current: CurrentWeatherDto?,
)

data class CurrentWeatherDto(
    @SerializedName("temperature_2m") val temperature: Double,
    @SerializedName("weather_code") val weatherCode: Int,
    @SerializedName("relative_humidity_2m") val humidity: Int,
    @SerializedName("wind_speed_10m") val windSpeed: Double,
    @SerializedName("surface_pressure") val pressure: Double,
)
