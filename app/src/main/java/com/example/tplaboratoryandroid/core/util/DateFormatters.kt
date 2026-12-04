package com.example.tplaboratoryandroid.core.util

import java.text.SimpleDateFormat
import java.util.Locale

object DateFormatters {
    private val indonesianLocale = Locale.Builder().setLanguage("id").setRegion("ID").build()

    private val inputPatterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd HH:mm:ss",
        "yyyy-MM-dd"
    )

    fun formatIndonesianDate(rawDate: String?): String? {
        val value = rawDate?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        for (pattern in inputPatterns) {
            val parsed = runCatching {
                SimpleDateFormat(pattern, Locale.US).apply { isLenient = false }.parse(value)
            }.getOrNull()
            if (parsed != null) {
                return SimpleDateFormat("dd MMMM yyyy", indonesianLocale).format(parsed)
            }
        }
        return value
    }

    fun formatDateRange(startDate: String?, endDate: String?): String? {
        val start = formatIndonesianDate(startDate)
        val end = formatIndonesianDate(endDate)
        return when {
            start != null && end != null -> "$start s.d. $end"
            start != null -> start
            end != null -> end
            else -> null
        }
    }
}
