package com.lifeos.data.di

import com.lifeos.core.device.DeviceIdProvider
import com.lifeos.core.id.IdGenerator
import com.lifeos.core.id.UuidV7Generator
import com.lifeos.core.time.Clock
import com.lifeos.core.time.SystemClock
import com.lifeos.data.db.LifeOsDatabase
import com.lifeos.data.device.RoomDeviceIdProvider
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dataModule = module {
    single<Clock> { SystemClock() }
    single<IdGenerator> { UuidV7Generator(clock = get()) }
    single<LifeOsDatabase> { LifeOsDatabase.create(androidContext()) }
    single { get<LifeOsDatabase>().appMetaDao() }
    single<DeviceIdProvider> { RoomDeviceIdProvider(appMetaDao = get(), idGenerator = get()) }
}
