package com.weathersnap.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.weathersnap.data.local.dao.DraftDao
import com.weathersnap.data.local.dao.ReportDao
import com.weathersnap.data.local.entity.DraftReportEntity
import com.weathersnap.data.local.entity.ReportEntity

/**
 * Main Room database for WeatherSnap.
 * Exports schema for version migration tracking.
 */
@Database(
    entities = [ReportEntity::class, DraftReportEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class WeatherSnapDatabase : RoomDatabase() {
    abstract fun reportDao(): ReportDao
    abstract fun draftDao(): DraftDao

    companion object {
        const val DATABASE_NAME = "weathersnap.db"
    }
}
