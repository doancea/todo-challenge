package com.kinsa.challenge

import android.app.Application
import com.kinsa.challenge.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            // Log Koin activity (Level.ERROR for production, Level.DEBUG for development)
            androidLogger(Level.DEBUG) // Use Level.ERROR or Level.NONE in release
            // Declare Android context
            androidContext(this@MyApp)
            // Declare modules to load
            modules(appModules)
        }
    }
}