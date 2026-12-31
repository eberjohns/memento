package com.eberjohns.memento.data

import com.eberjohns.memento.core.id.IdGenerator
import com.eberjohns.memento.data.db.AppMetaDao
import com.eberjohns.memento.data.db.AppMetaEntity
import com.eberjohns.memento.data.device.RoomDeviceIdProvider
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

private class FakeAppMetaDao : AppMetaDao {
    private val map = mutableMapOf<String, String>()
    override suspend fun getValue(key: String): String? = map[key]
    override suspend fun upsert(entry: AppMetaEntity) {
        map[entry.key] = entry.value
    }
}

private class FixedIdGenerator(private val id: String) : IdGenerator {
    override fun newId(): String = id
}

class RoomDeviceIdProviderTest {
    @Test
    fun createsOnceAndPersistsInAppMeta() = runTest {
        val dao = FakeAppMetaDao()
        val provider = RoomDeviceIdProvider(dao, FixedIdGenerator("device-uuid-1"))

        val first = provider.getOrCreateDeviceId()
        val second = provider.getOrCreateDeviceId()

        assertEquals("device-uuid-1", first)
        assertEquals("device-uuid-1", second)
        assertEquals("device-uuid-1", dao.getValue("device_id"))
    }
}
