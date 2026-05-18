package com.weathersnap.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing a saved weather report persisted to the database.
 */
@Entity(tableName = "weather_reports")
data class ReportEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "city_name")
    val cityName: String,

    @ColumnInfo(name = "latitude")
    val latitude: Double,

    @ColumnInfo(name = "longitude")
    val longitude: Double,

    @ColumnInfo(name = "temperature")
    val temperature: Double,

    @ColumnInfo(name = "condition")
    val condition: String,

    @ColumnInfo(name = "humidity")
    val humidity: Int,

    @ColumnInfo(name = "wind_speed")
    val windSpeed: Double,

    @ColumnInfo(name = "pressure")
    val pressure: Double,

    @ColumnInfo(name = "weather_code")
    val weatherCode: Int,

    @ColumnInfo(name = "notes")
    val notes: String,

    @ColumnInfo(name = "original_image_path")
    val originalImagePath: String?,

    @ColumnInfo(name = "compressed_image_path")
    val compressedImagePath: String?,

    @ColumnInfo(name = "original_image_size")
    val originalImageSize: Long,

    @ColumnInfo(name = "compressed_image_size")
    val compressedImageSize: Long,

    @ColumnInfo(name = "saved_at")
    val savedAt: Long,
)

/**
 * Room entity for storing draft reports that survive rotation and app backgrounding.
 */
@Entity(tableName = "draft_reports")
data class DraftReportEntity(
    @PrimaryKey
    @ColumnInfo(name = "draft_id")
    val draftId: String,

    @ColumnInfo(name = "city_name")
    val cityName: String?,

    @ColumnInfo(name = "latitude")
    val latitude: Double?,

    @ColumnInfo(name = "longitude")
    val longitude: Double?,

    @ColumnInfo(name = "temperature")
    val temperature: Double?,

    @ColumnInfo(name = "condition")
    val condition: String?,

    @ColumnInfo(name = "humidity")
    val humidity: Int?,

    @ColumnInfo(name = "wind_speed")
    val windSpeed: Double?,

    @ColumnInfo(name = "pressure")
    val pressure: Double?,

    @ColumnInfo(name = "weather_code")
    val weatherCode: Int?,

    @ColumnInfo(name = "image_uri")
    val imageUri: String?,

    @ColumnInfo(name = "notes")
    val notes: String,

    @ColumnInfo(name = "original_image_size")
    val originalImageSize: Long,

    @ColumnInfo(name = "compressed_image_size")
    val compressedImageSize: Long,

    @ColumnInfo(name = "last_updated_at")
    val lastUpdatedAt: Long,
)
