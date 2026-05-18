package com.weathersnap.presentation.navigation

/**
 * Sealed class defining all navigation destinations in WeatherSnap.
 */
sealed class Screen(val route: String) {
    object Weather : Screen("weather")
    object CreateReport : Screen("create_report/{draftId}") {
        fun createRoute(draftId: String) = "create_report/$draftId"
    }
    object Camera : Screen("camera/{draftId}") {
        fun createRoute(draftId: String) = "camera/$draftId"
    }
    object SavedReports : Screen("saved_reports")
}
