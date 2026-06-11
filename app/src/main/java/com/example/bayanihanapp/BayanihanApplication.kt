package com.example.bayanihanapp

import android.app.Application
import com.example.bayanihanapp.di.coreModule
import com.example.bayanihanapp.di.dataModule
import com.example.bayanihanapp.di.presentationModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

/**
 * Custom Application class that initializes Koin dependency injection
 * when the app starts. Registers all modules (core, data, presentation)
 * following the android-di-koin skill pattern.
 */
class BayanihanApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@BayanihanApplication)
            modules(
                // Core — SupabaseClient singleton
                coreModule,
                // Data — Repository implementations
                dataModule,
                // Presentation — ViewModels
                presentationModule
            )
        }
    }
}
