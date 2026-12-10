package com.toby1907.str3ky.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class SettingsRepository(private val dataStore: DataStore<Preferences>) {
    val prefs: Flow<Preferences> = dataStore.data
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val onboardingCompletedFlow: Flow<Boolean> = dataStore.data.map { pref ->
        pref[ONBOARDING_COMPLETED_KEY] ?: false
    }

    val homeTourCompletedFlow: Flow<Boolean> = dataStore.data.map { pref ->
        pref[HOME_TOUR_COMPLETED_KEY] ?: false
    }

    companion object {
        val FIRST_ENTRY_KEY = booleanPreferencesKey("first_entry")
        val ONBOARDING_COMPLETED_KEY = booleanPreferencesKey("onboarding_completed")
        val HOME_TOUR_COMPLETED_KEY = booleanPreferencesKey("home_tour_completed")
    }

    suspend fun checkFirstEntryStatus(): Boolean? {
        return dataStore.data.firstOrNull()?.get(FIRST_ENTRY_KEY)
    }

    fun updateEntryStatus() {
        scope.launch {
            dataStore.edit { pref ->
                pref[FIRST_ENTRY_KEY] = true
            }
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { pref ->
            pref[ONBOARDING_COMPLETED_KEY] = completed
        }
    }

    suspend fun setHomeTourCompleted(completed: Boolean) {
        dataStore.edit { pref ->
            pref[HOME_TOUR_COMPLETED_KEY] = completed
        }
    }

    suspend fun resetAppTour() {
        dataStore.edit { pref ->
            pref[ONBOARDING_COMPLETED_KEY] = false
            pref[HOME_TOUR_COMPLETED_KEY] = false
        }
    }
}
