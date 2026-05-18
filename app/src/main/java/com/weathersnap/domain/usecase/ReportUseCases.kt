package com.weathersnap.domain.usecase

import com.weathersnap.domain.model.WeatherReport
import com.weathersnap.domain.repository.ReportRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for saving a new weather report to the database.
 */
class SaveReportUseCase @Inject constructor(
    private val repository: ReportRepository,
) {
    suspend operator fun invoke(report: WeatherReport): Long {
        return repository.saveReport(report)
    }
}

/**
 * Use case for observing all saved reports as a reactive Flow.
 */
class GetReportsUseCase @Inject constructor(
    private val repository: ReportRepository,
) {
    operator fun invoke(): Flow<List<WeatherReport>> {
        return repository.getAllReports()
    }
}

/**
 * Use case for deleting a report by ID.
 */
class DeleteReportUseCase @Inject constructor(
    private val repository: ReportRepository,
) {
    suspend operator fun invoke(id: Long) {
        repository.deleteReport(id)
    }
}
