package io.github.deanalvero.nutshop

import android.app.Application
import io.github.deanalvero.nutshop.di.androidModule
import io.github.deanalvero.nutshop.di.sharedModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class NutshopApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@NutshopApplication)
            modules(androidModule, sharedModule)
        }
    }
}
