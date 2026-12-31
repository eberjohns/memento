package com.eberjohns.memento.core.device

/**
 * Provides a stable identifier for this device, persisted locally.
 */
interface DeviceIdProvider {
    suspend fun getOrCreateDeviceId(): String
}
