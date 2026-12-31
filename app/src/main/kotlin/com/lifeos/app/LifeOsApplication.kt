package com.lifeos.app

import android.app.Application
import com.lifeos.app.di.appModule
import com.lifeos.data.di.dataModule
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
