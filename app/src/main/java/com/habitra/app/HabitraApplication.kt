package com.habitra.app

import android.app.Application
import com.habitra.app.data.local.HabitraDatabase
import com.habitra.app.data.repository.HabitRepository
import com.habitra.app.domain.model.AppSettings
import com.habitra.app.domain.util.EffectiveDateProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Main Habitra Application class.
 * Initializes the offline database and app-wide singletons. No DI framework is used:
 * the object graph is small enough that manual wiring stays readable.
 */
class HabitraApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: HabitraDatabase by lazy {
        HabitraDatabase.getInstance(this)
    }

    val repository: HabitRepository by lazy {
        HabitRepository(database)
    }

    /** Persisted preferences, kept hot so the day-reset rule is available synchronously. */
    val settings: StateFlow<AppSettings> by lazy {
        repository.settings.stateIn(applicationScope, SharingStarted.Eagerly, AppSettings())
    }

    /** Resolves the effective date using the user's configured day reset. */
    val effectiveDateProvider: EffectiveDateProvider by lazy {
        EffectiveDateProvider(
            resetProvider = { settings.value.dayResetHour to settings.value.dayResetMinute }
        )
    }

    override fun onCreate() {
        super.onCreate()
        // Touch the flow once so the first database read happens before the UI asks for a date.
        applicationScope.launch { settings.value }
    }
}

