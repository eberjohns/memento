package com.eberjohns.memento.core.time

import org.junit.Assert.assertEquals
import org.junit.Test

class FakeClock(private var currentMs: Long = 1_700_000_000_000L) : Clock {
    override fun nowEpochMs(): Long = currentMs

    fun advanceBy(deltaMs: Long) {
        currentMs += deltaMs
    }
}

class ClockTest {
    @Test
    fun fakeClockAdvancesDeterministically() {
        val clock = FakeClock(1_000L)
        assertEquals(1_000L, clock.nowEpochMs())
        clock.advanceBy(500L)
        assertEquals(1_500L, clock.nowEpochMs())
    }
}
