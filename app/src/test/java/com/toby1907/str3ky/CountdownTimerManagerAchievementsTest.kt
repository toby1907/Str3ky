package com.toby1907.str3ky

import com.toby1907.str3ky.core.notification.NotificationAdapter
import com.toby1907.str3ky.core.notification.TimerServiceAdapter
import com.toby1907.str3ky.data.CountdownTimerManager
import com.toby1907.str3ky.data.DayProgress
import com.toby1907.str3ky.data.User
import com.toby1907.str3ky.repository.GoalRepository
import com.toby1907.str3ky.repository.UserRepository
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class CountdownTimerManagerAchievementsTest {

    private lateinit var manager: CountdownTimerManager
    private val timerServiceManager: TimerServiceAdapter = mock()
    private val goalRepository: GoalRepository = mock()
    private val notificationHelper: NotificationAdapter = mock()
    private val userRepository: UserRepository = mock()

    @Before
    fun setup() {
        manager = CountdownTimerManager(
            timerServiceManager,
            goalRepository,
            notificationHelper,
            userRepository
        )
    }

    @Test
    fun `onDayChallengeCompleted should update user only once when day transitions to completed`() = runBlocking {
        val user = User(
            id = 1,
            totalHoursSpent = 0.0,
            achievementsUnlocked = emptyList(),
            longestStreak = 0,
            currentStreak = 0,
            lastCompletedDate = 0L
        )
        whenever(userRepository.getUser()).thenReturn(flowOf(listOf(user)))

        // Set today's progress entry as not completed but with some hours
        val now = System.currentTimeMillis()
        manager.progressDate.value = now
        manager.dayProgressFlow.value = listOf(DayProgress(date = now, completed = false, hoursSpent = 1.0))

        // First call - should result in userRepository.update(...) once (as new completion)
        manager.onDayChallengeCompleted(true)
        // Verify asynchronously with Mockito timeout to wait for background coroutine to perform update
        org.mockito.Mockito.verify(userRepository, org.mockito.Mockito.timeout(1000).times(1)).update(any())

        // Second call - idempotent, should not call update again
        manager.onDayChallengeCompleted(true)
        // Still should only have been called once total
        org.mockito.Mockito.verify(userRepository, org.mockito.Mockito.timeout(500).times(1)).update(any())
    }

}















