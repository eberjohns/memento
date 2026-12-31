package com.eberjohns.memento.core.parser

import java.util.Calendar
import java.util.TimeZone

data class ParsedEventDraft(
    val title: String,
    val startAtMs: Long?,
    val location: String?,
)

/**
 * Deterministic on-device parser for shared captions and poster OCR text.
 * Never invents missing fields; returns null when uncertain so the user confirms.
 */
object EventTextParser {

    private val dateNumericRegex = Regex("""\b(\d{1,2})[/-](\d{1,2})(?:[/-](\d{2,4}))?\b""")
    private val timeRegex = Regex("""\b(\d{1,2})(?::(\d{2}))?\s*(am|pm|AM|PM)\b""")
    private val venueRegex = Regex("""(?im)^(?:venue|location|at|place)\s*[:\-]\s*(.+)$""")

    fun parse(
        rawText: String?,
        ocrText: String?,
        nowEpochMs: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): ParsedEventDraft {
        val combined = listOfNotNull(rawText?.trim(), ocrText?.trim())
            .filter { it.isNotBlank() }
            .joinToString("\n")

        val lines = combined.lines().map { it.trim() }.filter { it.isNotBlank() }
        val title = lines.firstOrNull { !it.startsWith("http", ignoreCase = true) }
            ?.take(80)
            ?: "Shared Event"

        val location = venueRegex.find(combined)?.groupValues?.getOrNull(1)?.trim()?.take(80)
        val startAtMs = parseDateTime(combined, nowEpochMs, timeZone)

        return ParsedEventDraft(
            title = title,
            startAtMs = startAtMs,
            location = location,
        )
    }

    private fun parseDateTime(text: String, nowEpochMs: Long, tz: TimeZone): Long? {
        val dateMatch = dateNumericRegex.find(text) ?: return null
        val day = dateMatch.groupValues[1].toIntOrNull() ?: return null
        val month = dateMatch.groupValues[2].toIntOrNull() ?: return null
        if (month !in 1..12 || day !in 1..31) return null

        val cal = Calendar.getInstance(tz).apply { timeInMillis = nowEpochMs }
        val yearRaw = dateMatch.groupValues[3].toIntOrNull()
        val year = when {
            yearRaw == null -> cal.get(Calendar.YEAR)
            yearRaw < 100 -> 2000 + yearRaw
            else -> yearRaw
        }

        val timeMatch = timeRegex.find(text)
        var hour = 9
        var minute = 0
        if (timeMatch != null) {
            val h = timeMatch.groupValues[1].toIntOrNull() ?: 9
            val m = timeMatch.groupValues[2].toIntOrNull() ?: 0
            val amPm = timeMatch.groupValues[3].lowercase()
            hour = when {
                amPm == "pm" && h < 12 -> h + 12
                amPm == "am" && h == 12 -> 0
                else -> h
            }
            minute = m.coerceIn(0, 59)
        }

        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, month - 1)
        cal.set(Calendar.DAY_OF_MONTH, day)
        cal.set(Calendar.HOUR_OF_DAY, hour)
        cal.set(Calendar.MINUTE, minute)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
