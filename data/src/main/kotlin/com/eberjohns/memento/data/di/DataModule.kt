package com.eberjohns.memento.data.di

import com.eberjohns.memento.core.device.DeviceIdProvider
import com.eberjohns.memento.core.id.IdGenerator
import com.eberjohns.memento.core.id.UuidV7Generator
import com.eberjohns.memento.core.repository.BackupRepository
import com.eberjohns.memento.core.repository.DraftStore
import com.eberjohns.memento.core.repository.NoteRepository
import com.eberjohns.memento.core.repository.SearchAndTagRepository
import com.eberjohns.memento.core.time.Clock
import com.eberjohns.memento.core.time.SystemClock
import com.eberjohns.memento.data.db.LifeOsDatabase
import com.eberjohns.memento.data.device.RoomDeviceIdProvider
import com.eberjohns.memento.data.repository.RoomBackupRepository
import com.eberjohns.memento.data.repository.RoomNoteRepository
import com.eberjohns.memento.data.repository.RoomSearchAndTagRepository
import com.eberjohns.memento.data.repository.SharedPrefsDraftStore
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dataModule = module {
    single<Clock> { SystemClock() }
    single<IdGenerator> { UuidV7Generator(clock = get()) }
    single<LifeOsDatabase> { LifeOsDatabase.create(androidContext()) }
    single { get<LifeOsDatabase>().appMetaDao() }
    single { get<LifeOsDatabase>().noteDao() }
    single { get<LifeOsDatabase>().tagDao() }
    single<DeviceIdProvider> { RoomDeviceIdProvider(appMetaDao = get(), idGenerator = get()) }
    single<DraftStore> { SharedPrefsDraftStore(androidContext()) }
    single<NoteRepository> {
        RoomNoteRepository(
            noteDao = get(),
            clock = get(),
            idGenerator = get(),
            deviceIdProvider = get(),
        )
    }
    single<SearchAndTagRepository> {
        RoomSearchAndTagRepository(
            database = get(),
            tagDao = get(),
            clock = get(),
            idGenerator = get(),
            deviceIdProvider = get(),
        )
    }
    single<BackupRepository> {
        RoomBackupRepository(
            context = androidContext(),
            database = get(),
            clock = get(),
            deviceIdProvider = get(),
        )
    }
}
