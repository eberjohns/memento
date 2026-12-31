package com.eberjohns.memento.app

import android.app.Application
import com.eberjohns.memento.app.di.appModule
import com.eberjohns.memento.data.di.dataModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class LifeOsApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@LifeOsApplication)
            modules(dataModule, appModule)
        }
    }
}
