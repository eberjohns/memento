package com.eberjohns.memento.core.id

import com.eberjohns.memento.core.time.FakeClock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IdGeneratorTest {

    @Test
    fun generatesValidUuidV7Format() {
        val clock = FakeClock(1_700_000_000_000L)
        val generator = UuidV7Generator(clock)
        val id = generator.newId()

        assertEquals(36, id.length)
        // Version nibble at index 14 must be '7'
        assertEquals('7', id[14])
        // Variant nibble at index 19 must be 8, 9, a, or b
        assertTrue(id[19] in setOf('8', '9', 'a', 'b'))
    }

    @Test
    fun generatesUniqueAndTimeOrderedIds() {
        val clock = FakeClock(1_700_000_000_000L)
        val generator = UuidV7Generator(clock)

        val ids = mutableListOf<String>()
        // Multiple IDs in the same millisecond
        repeat(50) {
            ids += generator.newId()
        }
        // Advance time and generate more
        repeat(50) {
            clock.advanceBy(5L)
            ids += generator.newId()
        }

        assertEquals(100, ids.toSet().size)
        for (i in 1 until ids.size) {
            assertTrue("Expected ${ids[i - 1]} < ${ids[i]}", ids[i - 1] < ids[i])
        }
    }
}
