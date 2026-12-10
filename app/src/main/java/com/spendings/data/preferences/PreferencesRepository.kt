package com.spendings.data.preferences

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import com.spendings.domain.cycle.SalaryCycle
import com.spendings.domain.model.DEFAULT_MINIMUM_SAVINGS
import com.spendings.domain.model.DEFAULT_SALARY
import com.spendings.domain.model.DEFAULT_SAVINGS_GOAL
import com.spendings.domain.model.UserSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

@Singleton
class PreferencesRepository @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val store = PreferenceDataStoreFactory.create(
        corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
        produceFile = { context.preferencesDataStoreFile("spendings_settings") },
    )

    val settings: Flow<UserSettings> = store.data.map { it.toSettings() }

    suspend fun current(): UserSettings = settings.first()

    suspend fun update(salary: Long, minimum: Long, goal: Long, payday: Int, language: String) {
        store.edit { prefs ->
            prefs[KEY_SALARY] = salary
            prefs[KEY_MINIMUM] = minimum
            prefs[KEY_GOAL] = goal
            prefs[KEY_PAYDAY] = payday
            prefs[KEY_LANGUAGE] = language
        }
    }

    suspend fun isOpeningSeeded(): Boolean = store.data.first()[KEY_OPENING] == true

    suspend fun setOpeningSeeded() {
        store.edit { prefs -> prefs[KEY_OPENING] = true }
    }

    suspend fun isPaydayManual(): Boolean = store.data.first()[KEY_MANUAL_PAYDAY] == true

    suspend fun setPaydayManual() {
        store.edit { prefs -> prefs[KEY_MANUAL_PAYDAY] = true }
    }

    suspend fun setTrackingSinceIfMissing(date: LocalDate) {
        store.edit { prefs ->
            if (prefs[KEY_TRACKING] == null) {
                prefs[KEY_TRACKING] = date.toEpochDay()
            }
        }
    }

    private fun Preferences.toSettings(): UserSettings {
        return UserSettings(
            monthlySalary = this[KEY_SALARY] ?: DEFAULT_SALARY,
            minimumSavings = this[KEY_MINIMUM] ?: DEFAULT_MINIMUM_SAVINGS,
            savingsGoal = this[KEY_GOAL] ?: DEFAULT_SAVINGS_GOAL,
            payday = this[KEY_PAYDAY] ?: SalaryCycle.DEFAULT_PAYDAY,
            language = this[KEY_LANGUAGE] ?: "system",
            trackingSince = this[KEY_TRACKING]?.let(LocalDate::ofEpochDay),
        )
    }

    private companion object {
        val KEY_SALARY = longPreferencesKey("monthly_salary")
        val KEY_MINIMUM = longPreferencesKey("minimum_savings")
        val KEY_GOAL = longPreferencesKey("savings_goal")
        val KEY_PAYDAY = intPreferencesKey("payday")
        val KEY_LANGUAGE = stringPreferencesKey("language")
        val KEY_TRACKING = longPreferencesKey("tracking_since")
        val KEY_OPENING = booleanPreferencesKey("opening_savings_seeded")
        val KEY_MANUAL_PAYDAY = booleanPreferencesKey("manual_payday")
    }
}
