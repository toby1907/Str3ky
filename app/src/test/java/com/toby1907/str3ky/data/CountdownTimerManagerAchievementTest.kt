package com.toby1907.str3ky.data

import com.toby1907.str3ky.core.notification.NotificationAdapter
import com.toby1907.str3ky.core.notification.TimerServiceAdapter
import com.toby1907.str3ky.repository.GoalRepository
import com.toby1907.str3ky.repository.UserRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CountdownTimerManagerAchievementTest {

    private class FakeUserRepository(initial: User) : UserRepository {
        private val userFlow = MutableStateFlow(listOf(initial))

        override suspend fun save(user: User) {
            userFlow.value = listOf(user)
        }

        override fun getUser(): Flow<List<User>> = userFlow

        override suspend fun deleteUsers(vararg users: User) = Unit

        override suspend fun update(user: User) {
            userFlow.value = listOf(user)
        }

        override suspend fun updateUserAtomically(transform: suspend (User) -> User) {
            val current = userFlow.value.firstOrNull() ?: return
            userFlow.value = listOf(transform(current))
        }

        override suspend fun addAchievementsAtomically(achievementsToAdd: List<Achievement>): List<Achievement> {
            val current = userFlow.value.firstOrNull() ?: return emptyList()
            val existing = current.achievementsUnlocked.map { it.name }.toSet()
            val toAdd = achievementsToAdd.filter { it.name !in existing }
            if (toAdd.isEmpty()) return emptyList()
            userFlow.value = listOf(current.copy(achievementsUnlocked = current.achievementsUnlocked + toAdd))
            return toAdd
        }
    }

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
            currentPhase: CountdownTimerManager.Phase,
            timeLeftInMillis: Long,
            focusCompleted: Int,
            breakCompleted: Int
        ) = Unit
        override fun showTimerCompletedNotification(
            finishedPhase: CountdownTimerManager.Phase,
            goalId: Int,
            progressDate: Long,
            sessionDuration: Long
        ) = Unit
        override fun updateTimerServiceNotification(
            currentPhase: CountdownTimerManager.Phase,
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
    fun `accumulateSessionHours increases user hours and unlocks hour achievement`() = runTest {
        val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
        val repo = FakeUserRepository(
            User(
                id = 1,
                totalHoursSpent = 9.0,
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
        testScheduler.advanceUntilIdle()

        val user = repo.getUser().first()[0]
        assertEquals(10.0, user.totalHoursSpent, 0.001)
        assertEquals(1, notifications.shown.size)
    }
}
