package com.spendings

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.spendings.data.preferences.PreferencesRepository
import com.spendings.data.security.PinSession
import com.spendings.worker.ReminderScheduler
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.runBlocking

@HiltAndroidApp
class SpendingsApp : Application() {
    @Inject lateinit var preferences: PreferencesRepository
    @Inject lateinit var pinSession: PinSession

    override fun onCreate() {
        super.onCreate()
        // Locale must be applied before the first activity draws. The read is a single local file.
        val settings = runBlocking { preferences.current() }
        LocaleApplicator.apply(settings.language)
        ReminderScheduler.schedule(this, settings.payday)
        registerActivityLifecycleCallbacks(BackgroundLock { pinSession.lock() })
    }
}

/** Locks when every activity has stopped. A rotation keeps one activity started. */
private class BackgroundLock(
    private val onBackground: () -> Unit,
) : Application.ActivityLifecycleCallbacks {
    private var started = 0

    override fun onActivityStarted(activity: Activity) {
        started++
    }

    override fun onActivityStopped(activity: Activity) {
        started = (started - 1).coerceAtLeast(0)
        if (started == 0) onBackground()
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
    override fun onActivityResumed(activity: Activity) = Unit
    override fun onActivityPaused(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
    override fun onActivityDestroyed(activity: Activity) = Unit
}
