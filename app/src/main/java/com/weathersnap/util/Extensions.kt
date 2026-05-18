package com.weathersnap.util

import java.text.DecimalFormat

/**
 * Extension functions and utility helpers for the WeatherSnap app.
 */

/** Formats a file size in bytes into a human-readable string (B, KB, MB). */
fun Long.toReadableFileSize(): String {
    if (this <= 0) return "0 B"
    val df = DecimalFormat("#.##")
    return when {
        this < 1024 -> "$this B"
        this < 1024 * 1024 -> "${df.format(this / 1024.0)} KB"
        else -> "${df.format(this / (1024.0 * 1024.0))} MB"
    }
}

/** Formats temperature with °C unit. */
fun Double.formatTemperature(): String = "${DecimalFormat("#.#").format(this)}°C"

/** Formats wind speed with km/h unit. */
fun Double.formatWindSpeed(): String = "${DecimalFormat("#.#").format(this)} km/h"

/** Formats pressure with hPa unit. */
fun Double.formatPressure(): String = "${DecimalFormat("#.#").format(this)} hPa"

/** Formats humidity as percentage. */
fun Int.formatHumidity(): String = "$this%"

/** Formats a timestamp as a readable date string. */
fun Long.toFormattedDate(): String {
    val sdf = java.text.SimpleDateFormat("MMM dd, yyyy HH:mm", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(this))
}
