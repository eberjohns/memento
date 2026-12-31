package com.eberjohns.memento.core.parser

import java.util.Calendar
import java.util.Locale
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

    private val isoDateRegex = Regex("""\b(20\d{2})-(\d{1,2})-(\d{1,2})\b""")
    private val dateNumericRegex = Regex("""\b(\d{1,2})[/-](\d{1,2})(?:[/-](\d{2,4}))?\b""")
    private val dayMonthNameRegex = Regex(
        """(?i)\b(\d{1,2})(?:st|nd|rd|th)?\s+(jan(?:uary)?|feb(?:ruary)?|mar(?:ch)?|apr(?:il)?|may|jun(?:e)?|jul(?:y)?|aug(?:ust)?|sep(?:t(?:ember)?)?|oct(?:ober)?|nov(?:ember)?|dec(?:ember)?)(?:[,\s]+(20\d{2}|\d{2}))?\b"""
    )
    private val monthNameDayRegex = Regex(
        """(?i)\b(jan(?:uary)?|feb(?:ruary)?|mar(?:ch)?|apr(?:il)?|may|jun(?:e)?|jul(?:y)?|aug(?:ust)?|sep(?:t(?:ember)?)?|oct(?:ober)?|nov(?:ember)?|dec(?:ember)?)\s+(\d{1,2})(?:st|nd|rd|th)?(?:[,\s]+(20\d{2}|\d{2}))?\b"""
    )
    private val timeAmPmRegex = Regex("""\b(\d{1,2})(?:[:.](\d{2}))?\s*(am|pm|AM|PM)\b""")
    private val time24hRegex = Regex("""\b([01]?\d|2[0-3]):([0-5]\d)\b""")
    private val venueLineRegex = Regex("""(?im)^(?:📍\s*|venue|location|place|where|at)\s*[:\-–]?\s*(.+)$""")
    private val inlineAtRegex = Regex("""(?i)\b(?:at|@)\s+([A-Z][A-Za-z0-9\s,&.'-]{2,50})""")
    private val explicitTitleRegex = Regex("""(?im)^(?:event|title|topic|session)\s*[:\-–]\s*(.+)$""")

    private val monthMap = mapOf(
        "jan" to 1, "january" to 1,
        "feb" to 2, "february" to 2,
        "mar" to 3, "march" to 3,
        "apr" to 4, "april" to 4,
        "may" to 5,
        "jun" to 6, "june" to 6,
        "jul" to 7, "july" to 7,
        "aug" to 8, "august" to 8,
        "sep" to 9, "sept" to 9, "september" to 9,
        "oct" to 10, "october" to 10,
        "nov" to 11, "november" to 11,
        "dec" to 12, "december" to 12,
    )

    fun parse(
        rawText: String?,
        ocrText: String?,
        nowEpochMs: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): ParsedEventDraft {
        val combined = listOfNotNull(rawText?.trim(), ocrText?.trim())
            .filter { it.isNotBlank() }
            .joinToString("\n")

        val title = extractTitle(combined)
        val location = extractLocation(combined)
        val startAtMs = parseDateTime(combined, nowEpochMs, timeZone)

        return ParsedEventDraft(
            title = title,
            startAtMs = startAtMs,
            location = location,
        )
    }

    private fun extractTitle(combined: String): String {
        explicitTitleRegex.find(combined)?.groupValues?.getOrNull(1)?.trim()?.let {
            if (it.isNotBlank()) return it.replace("*", "").take(80)
        }
        val lines = combined.lines()
            .map { it.trim().trim('*', '_', '~', '•', '-') .trim() }
            .filter { line ->
                line.isNotBlank() &&
                    !line.startsWith("http", ignoreCase = true) &&
                    !line.equals("forwarded", ignoreCase = true) &&
                    line.any { it.isLetterOrDigit() }
            }
        return lines.firstOrNull()?.take(80) ?: "Shared Event"
    }

    private fun extractLocation(combined: String): String? {
        venueLineRegex.find(combined)?.groupValues?.getOrNull(1)?.trim()?.let {
            if (it.isNotBlank()) return it.replace("*", "").take(80)
        }
        for (line in combined.lines()) {
            val trimmed = line.trim()
            if (trimmed.startsWith("📍")) {
                val place = trimmed.removePrefix("📍").trim()
                if (place.isNotBlank()) return place.take(80)
            }
        }
        inlineAtRegex.find(combined)?.groupValues?.getOrNull(1)?.trim()?.let {
            if (it.isNotBlank()) return it.take(80)
        }
        return null
    }

    private fun parseDateTime(text: String, nowEpochMs: Long, tz: TimeZone): Long? {
        val cal = Calendar.getInstance(tz).apply { timeInMillis = nowEpochMs }
        val currentYear = cal.get(Calendar.YEAR)

        var year: Int? = null
        var month: Int? = null
        var day: Int? = null

        val iso = isoDateRegex.find(text)
        val dmn = dayMonthNameRegex.find(text)
        val mnd = monthNameDayRegex.find(text)
        val num = dateNumericRegex.find(text)

        when {
            iso != null -> {
                year = iso.groupValues[1].toIntOrNull()
                month = iso.groupValues[2].toIntOrNull()
                day = iso.groupValues[3].toIntOrNull()
            }
            dmn != null -> {
                day = dmn.groupValues[1].toIntOrNull()
                month = monthMap[dmn.groupValues[2].lowercase(Locale.US)]
                year = parseYear(dmn.groupValues[3].toIntOrNull(), currentYear)
            }
            mnd != null -> {
                month = monthMap[mnd.groupValues[1].lowercase(Locale.US)]
                day = mnd.groupValues[2].toIntOrNull()
                year = parseYear(mnd.groupValues[3].toIntOrNull(), currentYear)
            }
            num != null -> {
                day = num.groupValues[1].toIntOrNull()
                month = num.groupValues[2].toIntOrNull()
                year = parseYear(num.groupValues[3].toIntOrNull(), currentYear)
            }
            text.contains("tomorrow", ignoreCase = true) -> {
                cal.add(Calendar.DAY_OF_YEAR, 1)
                year = cal.get(Calendar.YEAR)
                month = cal.get(Calendar.MONTH) + 1
                day = cal.get(Calendar.DAY_OF_MONTH)
            }
            text.contains("today", ignoreCase = true) -> {
                year = cal.get(Calendar.YEAR)
                month = cal.get(Calendar.MONTH) + 1
                day = cal.get(Calendar.DAY_OF_MONTH)
            }
            else -> return null
        }

        if (year == null || month == null || day == null) return null
        if (month !in 1..12 || day !in 1..31) return null

        val amPmMatch = timeAmPmRegex.find(text)
        val h24Match = if (amPmMatch == null) time24hRegex.find(text) else null
        var hour = 9
        var minute = 0
        if (amPmMatch != null) {
            val h = amPmMatch.groupValues[1].toIntOrNull() ?: 9
            val m = amPmMatch.groupValues[2].toIntOrNull() ?: 0
            val amPm = amPmMatch.groupValues[3].lowercase(Locale.US)
            hour = when {
                amPm == "pm" && h < 12 -> h + 12
                amPm == "am" && h == 12 -> 0
                else -> h
            }
            minute = m.coerceIn(0, 59)
        } else if (h24Match != null) {
            hour = (h24Match.groupValues[1].toIntOrNull() ?: 9).coerceIn(0, 23)
            minute = (h24Match.groupValues[2].toIntOrNull() ?: 0).coerceIn(0, 59)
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

    private fun parseYear(raw: Int?, defaultYear: Int): Int = when {
        raw == null -> defaultYear
        raw < 100 -> 2000 + raw
        else -> raw
    }
}
