package com.eberjohns.memento.core.parser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.TimeZone

class EventTextParserTest {

    @Test
    fun parsesTitleVenueAndDateTimeDeterministically() {
        val text = """
            Tech Fest Hackathon
            Date: 15/01/2027 at 10:30 AM
            Venue: Main Auditorium
        """.trimIndent()

        val parsed = EventTextParser.parse(
            rawText = text,
            ocrText = null,
            nowEpochMs = 1_700_000_000_000L,
            timeZone = TimeZone.getTimeZone("UTC"),
        )

        assertEquals("Tech Fest Hackathon", parsed.title)
        assertEquals("Main Auditorium", parsed.location)
        assertNotNull(parsed.startAtMs)
    }

    @Test
    fun returnsNullStartAtWhenNoDatePresent() {
        val parsed = EventTextParser.parse(
            rawText = "Just a flyer with no date",
            ocrText = null,
            nowEpochMs = 1_700_000_000_000L,
        )
        assertEquals("Just a flyer with no date", parsed.title)
        assertNull(parsed.startAtMs)
    }
}
