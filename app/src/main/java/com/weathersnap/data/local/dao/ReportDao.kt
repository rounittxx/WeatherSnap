package com.weathersnap.data.local.dao

import androidx.room.*
import com.weathersnap.data.local.entity.ReportEntity
import kotlinx.coroutines.flow.Flow

/**
 * Room DAO for weather report CRUD operations.
 */
@Dao
interface ReportDao {

    @Query("SELECT * FROM weather_reports ORDER BY saved_at DESC")
    fun getAllReports(): Flow<List<ReportEntity>>

    @Query("SELECT * FROM weather_reports WHERE id = :id")
    suspend fun getReportById(id: Long): ReportEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: ReportEntity): Long

    @Query("DELETE FROM weather_reports WHERE id = :id")
    suspend fun deleteReportById(id: Long)

    @Delete
    suspend fun deleteReport(report: ReportEntity)

    @Query("SELECT COUNT(*) FROM weather_reports")
    suspend fun getReportCount(): Int
}
