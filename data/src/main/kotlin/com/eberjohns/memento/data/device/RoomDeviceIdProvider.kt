package com.eberjohns.memento.data.device

import com.eberjohns.memento.core.device.DeviceIdProvider
import com.eberjohns.memento.core.id.IdGenerator
import com.eberjohns.memento.data.db.AppMetaDao
import com.eberjohns.memento.data.db.AppMetaEntity
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Persists a generated UUIDv7 device identifier in app_meta on first run.
 */
class RoomDeviceIdProvider(
    private val appMetaDao: AppMetaDao,
    private val idGenerator: IdGenerator,
) : DeviceIdProvider {

    private val mutex = Mutex()

    @Volatile
    private var cachedId: String? = null

    override suspend fun getOrCreateDeviceId(): String {
        cachedId?.let { return it }
        return mutex.withLock {
            cachedId?.let { return@withLock it }
            val existing = appMetaDao.getValue(KEY_DEVICE_ID)
            val resolved = if (existing != null) {
                existing
            } else {
                val created = idGenerator.newId()
                appMetaDao.upsert(AppMetaEntity(key = KEY_DEVICE_ID, value = created))
                created
            }
            cachedId = resolved
            resolved
        }
    }

    private companion object {
        const val KEY_DEVICE_ID = "device_id"
    }
}
