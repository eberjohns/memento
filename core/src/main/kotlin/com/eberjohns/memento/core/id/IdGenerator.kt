package com.eberjohns.memento.core.id

import com.eberjohns.memento.core.time.Clock
import java.security.SecureRandom
import java.util.Random

/**
 * Generates unique record identifiers.
 */
interface IdGenerator {
    fun newId(): String
}

/**
 * Generates RFC 9562 UUIDv7 strings (time-ordered, 48-bit UTC epoch ms prefix).
 * Uses a monotonic 12-bit sequence when multiple IDs are created in the same millisecond
 * so IDs always sort in creation order.
 */
class UuidV7Generator(
    private val clock: Clock,
    private val random: Random = SecureRandom(),
) : IdGenerator {

    private var lastMs: Long = -1L
    private var seq: Int = 0

    @Synchronized
    override fun newId(): String {
        var now = clock.nowEpochMs()
        if (now <= lastMs) {
            // Keep monotonic order within the same millisecond.
            seq = (seq + 1) and 0x0FFF
            if (seq == 0) {
                now = lastMs + 1
            } else {
                now = lastMs
            }
        } else {
            seq = random.nextInt(0x1000)
        }
        lastMs = now

        val msb = ((now and 0xFFFF_FFFF_FFFFL) shl 16) or
            (0x7L shl 12) or
            (seq.toLong() and 0x0FFFL)

        val randB = random.nextLong()
        val lsb = (0x2L shl 62) or (randB and 0x3FFF_FFFF_FFFF_FFFFL)

        return formatUuid(msb, lsb)
    }

    private fun formatUuid(msb: Long, lsb: Long): String {
        val hex = CharArray(36)
        writeHex(hex, 0, msb ushr 32, 8)
        hex[8] = '-'
        writeHex(hex, 9, msb ushr 16, 4)
        hex[13] = '-'
        writeHex(hex, 14, msb, 4)
        hex[18] = '-'
        writeHex(hex, 19, lsb ushr 48, 4)
        hex[23] = '-'
        writeHex(hex, 24, lsb, 12)
        return String(hex)
    }

    private fun writeHex(out: CharArray, offset: Int, value: Long, digits: Int) {
        for (i in 0 until digits) {
            val shift = (digits - 1 - i) * 4
            val nibble = ((value ushr shift) and 0xFL).toInt()
            out[offset + i] = HEX_CHARS[nibble]
        }
    }

    private companion object {
        const val HEX_CHARS = "0123456789abcdef"
    }
}
