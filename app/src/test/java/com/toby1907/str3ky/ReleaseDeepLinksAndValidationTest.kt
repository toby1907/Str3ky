package com.toby1907.str3ky

import com.toby1907.str3ky.data.DayProgress
import com.toby1907.str3ky.data.Duration
import com.toby1907.str3ky.data.Goal
import com.toby1907.str3ky.data.InvalidGoalException
import com.toby1907.str3ky.data.Occurrence
import com.toby1907.str3ky.data.OccurrenceSelection
import com.toby1907.str3ky.repository.GoalRepository
import com.toby1907.str3ky.ui.nav.MY_URI
import com.toby1907.str3ky.ui.nav.MY_URI_ACHIEVEMENTS_SCREEN
import com.toby1907.str3ky.ui.nav.MY_URI_PROGRESS_SCREEN
import com.toby1907.str3ky.ui.nav.MY_URI_SESSION_SCREEN
import com.toby1907.str3ky.use_case.AddGoal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class ReleaseDeepLinksAndValidationTest {

    private class NoOpGoalRepository : GoalRepository {
        override fun getGoal(id: Int): Flow<Goal?> = flowOf(null)
        override suspend fun delete(goal: Goal) {}
        override suspend fun save(goal: Goal, callback: (Int) -> Unit) = callback(1)
        override suspend fun update(goal: Goal) {}
        override fun getAllGoals(): Flow<List<Goal>> = flowOf(emptyList())
        override fun getGoalsForUser(userId: Int): Flow<List<Goal>> = flowOf(emptyList())
        override fun scheduleRemindersForGoal(goal: Goal, dayProgressList: List<DayProgress>) {}
        override fun cancelRemindersForGoal(goal: Goal, dayProgressList: List<DayProgress>) {}
        override fun cancelReminderForDayProgress(goal: Goal, dayProgress: DayProgress) {}
    }

    @Test
    fun deepLinks_useStr3kySchemeAndIncludeRequiredParams() {
        val uris = listOf(MY_URI, MY_URI_SESSION_SCREEN, MY_URI_PROGRESS_SCREEN, MY_URI_ACHIEVEMENTS_SCREEN)
        uris.forEach { uri ->
            assertTrue("Expected str3ky:// scheme in $uri", uri.startsWith("str3ky://"))
            assertFalse("Unexpected placeholder scheme in $uri", uri.contains("myapp://"))
        }
        assertTrue(MY_URI_PROGRESS_SCREEN.contains("progressDate={progressDate}"))
    }

    @Test
    fun addGoal_rejectsBlankTitleWithChallengeCopy() = runTest {
        val addGoal = AddGoal(NoOpGoalRepository())
        val blankGoal = Goal(
            title = "   ",
            description = "",
            durationInfo = Duration(isCompleted = false, countdownTime = 0.0),
            occurrence = OccurrenceSelection(Occurrence.DAILY, emptySet()),
            alarmTime = null,
            startDate = 0L,
            progress = emptyList(),
            color = 0,
            completed = false,
            focusSet = 0L,
            noOfDays = 7,
            userId = 1
        )
        try {
            addGoal(blankGoal)
            fail("Expected InvalidGoalException for blank title")
        } catch (e: InvalidGoalException) {
            assertTrue(e.message?.contains("challenge", ignoreCase = true) == true)
            assertFalse(e.message?.contains("note", ignoreCase = true) == true)
        }
    }
}
