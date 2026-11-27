package com.habitra.app

import android.app.Application
import com.habitra.app.data.local.HabitraDatabase

/**
 * Main Habitra Application class.
 * Initializes core offline database and app-wide singletons.
 */
class HabitraApplication : Application() {

    val database: HabitraDatabase by lazy {
        HabitraDatabase.getInstance(this)
    }

    override fun onCreate() {
        super.onCreate()
    }
}
