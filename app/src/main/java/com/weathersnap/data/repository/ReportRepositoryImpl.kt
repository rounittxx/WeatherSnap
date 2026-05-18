package com.weathersnap.data.repository

import com.weathersnap.data.local.dao.ReportDao
import com.weathersnap.data.local.entity.ReportEntity
import com.weathersnap.domain.model.WeatherReport
import com.weathersnap.domain.repository.ReportRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of [ReportRepository] backed by Room database.
 */
@Singleton
class ReportRepositoryImpl @Inject constructor(
    private val reportDao: ReportDao,
) : ReportRepository {

    override fun getAllReports(): Flow<List<WeatherReport>> {
        return reportDao.getAllReports().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun saveReport(report: WeatherReport): Long = withContext(Dispatchers.IO) {
        reportDao.insertReport(report.toEntity())
    }

    override suspend fun deleteReport(id: Long) = withContext(Dispatchers.IO) {
        reportDao.deleteReportById(id)
    }

    override suspend fun getReportById(id: Long): WeatherReport? = withContext(Dispatchers.IO) {
        reportDao.getReportById(id)?.toDomain()
    }

    private fun WeatherReport.toEntity(): ReportEntity = ReportEntity(
        id = id,
        cityName = cityName,
        latitude = latitude,
        longitude = longitude,
        temperature = temperature,
        condition = condition,
        humidity = humidity,
        windSpeed = windSpeed,
        pressure = pressure,
        weatherCode = weatherCode,
        notes = notes,
        originalImagePath = originalImagePath,
        compressedImagePath = compressedImagePath,
        originalImageSize = originalImageSize,
        compressedImageSize = compressedImageSize,
        savedAt = savedAt,
    )

    private fun ReportEntity.toDomain(): WeatherReport = WeatherReport(
        id = id,
        cityName = cityName,
        latitude = latitude,
        longitude = longitude,
        temperature = temperature,
        condition = condition,
        humidity = humidity,
        windSpeed = windSpeed,
        pressure = pressure,
        weatherCode = weatherCode,
        notes = notes,
        originalImagePath = originalImagePath,
        compressedImagePath = compressedImagePath,
        originalImageSize = originalImageSize,
        compressedImageSize = compressedImageSize,
        savedAt = savedAt,
    )
}
