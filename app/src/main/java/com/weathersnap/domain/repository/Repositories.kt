package com.weathersnap.domain.repository

import com.weathersnap.domain.model.City
import com.weathersnap.domain.model.Weather
import com.weathersnap.domain.model.WeatherReport
import kotlinx.coroutines.flow.Flow

/**
 * Contract for weather-related data operations.
 */
interface WeatherRepository {
    suspend fun searchCities(query: String): Result<List<City>>
    suspend fun getWeather(latitude: Double, longitude: Double, city: City): Result<Weather>
}

/**
 * Contract for report persistence operations.
 */
interface ReportRepository {
    fun getAllReports(): Flow<List<WeatherReport>>
    suspend fun saveReport(report: WeatherReport): Long
    suspend fun deleteReport(id: Long)
    suspend fun getReportById(id: Long): WeatherReport?
}

/**
 * Contract for draft report persistence (survives rotation & backgrounding).
 */
interface DraftRepository {
    suspend fun saveDraft(
        draftId: String,
        weather: com.weathersnap.domain.model.Weather?,
        imageUri: String?,
        notes: String,
        originalSize: Long,
        compressedSize: Long,
    )
    suspend fun getDraft(draftId: String): com.weathersnap.domain.model.DraftReport?
    suspend fun deleteDraft(draftId: String)
    suspend fun clearAllDrafts()
}
