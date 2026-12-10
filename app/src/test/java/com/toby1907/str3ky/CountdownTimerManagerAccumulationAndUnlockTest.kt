package com.toby1907.str3ky

import com.toby1907.str3ky.core.notification.NotificationAdapter
import com.toby1907.str3ky.core.notification.TimerServiceAdapter
import com.toby1907.str3ky.data.Achievement
import com.toby1907.str3ky.data.CountdownTimerManager
import com.toby1907.str3ky.data.CountdownTimerManager.Phase
import com.toby1907.str3ky.data.DayProgress
import com.toby1907.str3ky.data.Goal
import com.toby1907.str3ky.data.User
import com.toby1907.str3ky.repository.GoalRepository
import com.toby1907.str3ky.repository.UserRepository
import com.toby1907.str3ky.ui.components.IconKey
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CountdownTimerManagerAccumulationAndUnlockTest {

    private class FakeTimerServiceAdapter : TimerServiceAdapter {
        override fun startTimerService(suppressNextFinished: Boolean) = Unit
        override fun stopTimerService() = Unit
    }

    private class FakeGoalRepository : GoalRepository {
        override fun getGoal(id: Int): Flow<Goal?> = flowOf(null)
        override suspend fun delete(goal: Goal) = Unit
        override suspend fun save(goal: Goal, callback: (Int) -> Unit) = Unit
        override suspend fun update(goal: Goal) = Unit
        override fun getAllGoals(): Flow<List<Goal>> = flowOf(emptyList())
        override fun getGoalsForUser(userId: Int): Flow<List<Goal>> = flowOf(emptyList())
        override fun scheduleRemindersForGoal(goal: Goal, dayProgressList: List<DayProgress>) = Unit
        override fun cancelRemindersForGoal(goal: Goal, dayProgressList: List<DayProgress>) = Unit
        override fun cancelReminderForDayProgress(goal: Goal, dayProgress: DayProgress) = Unit
    }

    private class FakeUserRepository(initial: User) : UserRepository {
        private val state = MutableStateFlow(listOf(initial))
        override suspend fun save(user: User) {
            state.value = listOf(user)
        }
        override fun getUser(): Flow<List<User>> = state
        override suspend fun deleteUsers(vararg users: User) = Unit
        override suspend fun update(user: User) {
            state.value = listOf(user)
        }
        override suspend fun updateUserAtomically(transform: suspend (User) -> User) {
            val current = state.value.firstOrNull() ?: return
            state.value = listOf(transform(current))
        }
        override suspend fun addAchievementsAtomically(achievementsToAdd: List<Achievement>): List<Achievement> {
            val current = state.value.firstOrNull() ?: return emptyList()
            val existing = current.achievementsUnlocked.map { it.name }.toSet()
            val toAdd = achievementsToAdd.filter { it.name !in existing }
            if (toAdd.isEmpty()) return emptyList()
            state.value = listOf(current.copy(achievementsUnlocked = current.achievementsUnlocked + toAdd))
            return toAdd
        }
    }

    private class FakeNotificationAdapter : NotificationAdapter {
        val shown = mutableListOf<Achievement>()
        override fun removeTimerCompletedNotification() = Unit
        override fun removeTimerServiceNotification() = Unit
        override fun removeResumeTimerNotification() = Unit
        override fun showAchievementUnlockedNotification(achievement: Achievement) {
            shown.add(achievement)
        }
        override fun showTimerServiceNotification() = Unit
        override fun showResumeTimerNotification(
            currentPhase: Phase,
            timeLeftInMillis: Long,
            focusCompleted: Int,
            breakCompleted: Int
        ) = Unit
        override fun showTimerCompletedNotification(
            finishedPhase: Phase,
            goalId: Int,
            progressDate: Long,
            sessionDuration: Long
        ) = Unit
        override fun updateTimerServiceNotification(
            currentPhase: Phase,
            timeLeftInMillis: Long,
            timerRunning: Boolean,
            goalId: Int,
            totalSessions: Int,
            sessionDuration: Int,
            progressDate: Long,
            focusCompleted: Int,
            breakCompleted: Int
        ) = Unit
    }

    @Test
    fun `accumulateSessionHours updates progress and user total`() = runTest {
        val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
        val repo = FakeUserRepository(
            User(
                id = 1,
                totalHoursSpent = 1.0,
                achievementsUnlocked = emptyList(),
                longestStreak = 0,
                currentStreak = 0,
                lastCompletedDate = 0L
            )
        )
        val notifications = FakeNotificationAdapter()
        val manager = CountdownTimerManager(
            timerServiceAdapter = FakeTimerServiceAdapter(),
            goalRepository = FakeGoalRepository(),
            notificationAdapter = notifications,
            userRepository = repo,
            externalScope = scope
        )

        val now = System.currentTimeMillis()
        manager.progressDate.value = now
        manager.dayProgressFlow.value = listOf(DayProgress(date = now, completed = false, hoursSpent = 0.0))
        manager.accumulateSessionHours(0.5)
        scope.advanceUntilIdle()

        val day = manager.dayProgressFlow.value.first()
        assertEquals(0.5, day.hoursSpent, 0.0001)
        assertEquals(1.5, repo.getUser().first()[0].totalHoursSpent, 0.0001)
    }

    @Test
    fun `accumulateSessionHours can unlock and notify achievements`() = runTest {
        val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
        val repo = FakeUserRepository(
            User(
                id = 2,
                totalHoursSpent = 9.5,
                achievementsUnlocked = emptyList(),
                longestStreak = 0,
                currentStreak = 0,
                lastCompletedDate = 0L
            )
        )
        val notifications = FakeNotificationAdapter()
        val manager = CountdownTimerManager(
            timerServiceAdapter = FakeTimerServiceAdapter(),
            goalRepository = FakeGoalRepository(),
            notificationAdapter = notifications,
            userRepository = repo,
            externalScope = scope
        )

        manager.progressDate.value = System.currentTimeMillis()
        manager.accumulateSessionHours(1.0)
        scope.advanceUntilIdle()

        assertTrue(notifications.shown.any { it.name == "Time Traveler" || it.iconKey == IconKey.GROUP })
    }
}
