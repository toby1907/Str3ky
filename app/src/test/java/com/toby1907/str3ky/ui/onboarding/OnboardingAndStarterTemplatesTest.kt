package com.toby1907.str3ky.ui.onboarding

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.toby1907.str3ky.repository.SettingsRepository
import com.toby1907.str3ky.ui.main.components.defaultStarterTemplates
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingAndStarterTemplatesTest {

    private class InMemoryPreferencesDataStore : DataStore<Preferences> {
        private val state = MutableStateFlow(emptyPreferences())
        override val data: Flow<Preferences> = state

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
            val updated = transform(state.value)
            state.value = updated
            return updated
        }
    }

    @Test
    fun settingsRepository_tracksOnboardingAndHomeTourAndSupportsReset() = runTest {
        val repo = SettingsRepository(InMemoryPreferencesDataStore())

        assertFalse(repo.onboardingCompletedFlow.first())
        assertFalse(repo.homeTourCompletedFlow.first())

        repo.setOnboardingCompleted(true)
        assertTrue(repo.onboardingCompletedFlow.first())
        assertFalse(repo.homeTourCompletedFlow.first())

        repo.setHomeTourCompleted(true)
        assertTrue(repo.homeTourCompletedFlow.first())

        repo.resetAppTour()
        assertFalse(repo.onboardingCompletedFlow.first())
        assertFalse(repo.homeTourCompletedFlow.first())
    }

    @Test
    fun starterTemplatesAndTourSteps_areValidAndNonEmpty() {
        assertEquals(3, defaultStarterTemplates.size)
        defaultStarterTemplates.forEach { template ->
            assertTrue(template.title.isNotBlank())
            assertTrue(template.focusMinutes > 0)
            assertTrue(template.noOfDays > 0)
        }

        assertEquals(3, defaultHomeTourSteps.size)
        assertEquals(
            setOf(HomeTourTarget.ADD_FAB, HomeTourTarget.ACHIEVEMENTS, HomeTourTarget.MORE_MENU),
            defaultHomeTourSteps.map { it.target }.toSet()
        )
    }
}
