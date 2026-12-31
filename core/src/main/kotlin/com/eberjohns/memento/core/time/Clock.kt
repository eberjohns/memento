package com.eberjohns.memento.core.time

/**
 * Provides the current UTC time in epoch milliseconds.
 * Abstracted behind an interface so tests can control time deterministically.
 */
interface Clock {
    fun nowEpochMs(): Long
}

class SystemClock : Clock {
    override fun nowEpochMs(): Long = System.currentTimeMillis()
}
