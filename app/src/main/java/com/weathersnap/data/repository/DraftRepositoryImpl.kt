package com.weathersnap.data.repository

import com.weathersnap.data.local.dao.DraftDao
import com.weathersnap.data.local.entity.DraftReportEntity
import com.weathersnap.domain.model.City
import com.weathersnap.domain.model.DraftReport
import com.weathersnap.domain.model.Weather
import com.weathersnap.domain.model.WeatherConditionMapper
import com.weathersnap.domain.repository.DraftRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of [DraftRepository] using Room for lifecycle-safe draft persistence.
 */
@Singleton
class DraftRepositoryImpl @Inject constructor(
    private val draftDao: DraftDao,
) : DraftRepository {

    override suspend fun saveDraft(
        draftId: String,
        weather: Weather?,
        imageUri: String?,
        notes: String,
        originalSize: Long,
        compressedSize: Long,
    ) = withContext(Dispatchers.IO) {
        draftDao.insertOrUpdateDraft(
            DraftReportEntity(
                draftId = draftId,
                cityName = weather?.city?.name,
                latitude = weather?.city?.latitude,
                longitude = weather?.city?.longitude,
                temperature = weather?.temperature,
                condition = weather?.condition,
                humidity = weather?.humidity,
                windSpeed = weather?.windSpeed,
                pressure = weather?.pressure,
                weatherCode = weather?.weatherCode,
                imageUri = imageUri,
                notes = notes,
                originalImageSize = originalSize,
                compressedImageSize = compressedSize,
                lastUpdatedAt = System.currentTimeMillis(),
            )
        )
    }

    override suspend fun getDraft(draftId: String): DraftReport? = withContext(Dispatchers.IO) {
        draftDao.getDraft(draftId)?.toDomain()
    }

    override suspend fun deleteDraft(draftId: String) = withContext(Dispatchers.IO) {
        draftDao.deleteDraft(draftId)
    }

    override suspend fun clearAllDrafts() = withContext(Dispatchers.IO) {
        draftDao.clearAllDrafts()
    }

    private fun DraftReportEntity.toDomain(): DraftReport {
        val city = if (cityName != null && latitude != null && longitude != null) {
            City(
                id = 0L,
                name = cityName,
                latitude = latitude,
                longitude = longitude,
                country = "",
                countryCode = "",
            )
        } else null

        val weather = if (city != null && temperature != null && weatherCode != null &&
            humidity != null && windSpeed != null && pressure != null && condition != null
        ) {
            Weather(
                city = city,
                temperature = temperature,
                weatherCode = weatherCode,
                condition = condition,
                humidity = humidity,
                windSpeed = windSpeed,
                pressure = pressure,
            )
        } else null

        return DraftReport(
            id = draftId,
            weather = weather,
            imageUri = imageUri,
            notes = notes,
            originalImageSize = originalImageSize,
            compressedImageSize = compressedImageSize,
            lastUpdatedAt = lastUpdatedAt,
        )
    }
}
