package com.weathersnap.data.remote.api

import com.weathersnap.data.remote.dto.WeatherResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit interface for Open-Meteo Weather Forecast API.
 * Base URL: https://api.open-meteo.com/
 */
interface WeatherApiService {

    @GET("v1/forecast")
    suspend fun getWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,weather_code,relative_humidity_2m,wind_speed_10m,surface_pressure",
        @Query("wind_speed_unit") windSpeedUnit: String = "kmh",
        @Query("timezone") timezone: String = "auto",
    ): WeatherResponseDto
}
