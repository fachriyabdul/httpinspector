package com.fachriyabdul.httpinspector.core.presentation

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

public object HttpInspectorFormatting {
    public fun formatDuration(ms: Long?): String {
        val value = ms ?: return "-"
        return if (value < 1_000L) {
            "$value ms"
        } else {
            String.format(Locale.US, "%.1f s", value / 1_000.0)
        }
    }

    public fun formatBytes(bytes: Long?): String {
        val value = bytes ?: return "-"
        if (abs(value) < 1_024L) return "$value B"
        val units = arrayOf("KiB", "MiB", "GiB")
        var scaled = value.toDouble() / 1_024.0
        var unitIndex = 0
        while (abs(scaled) >= 1_024.0 && unitIndex < units.lastIndex) {
            scaled /= 1_024.0
            unitIndex++
        }
        return String.format(Locale.US, "%.1f %s", scaled, units[unitIndex])
    }

    public fun formatTimestamp(epochMillis: Long): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)
            .apply { timeZone = TimeZone.getTimeZone("UTC") }
            .format(Date(epochMillis))
}
