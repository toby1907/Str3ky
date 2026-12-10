package com.toby1907.str3ky

import com.toby1907.str3ky.core.notification.NotificationAdapter
import com.toby1907.str3ky.core.notification.TimerServiceAdapter
import com.toby1907.str3ky.data.CountdownTimerManager
import com.toby1907.str3ky.data.CountdownTimerManager.Phase
import com.toby1907.str3ky.data.TimerState
import com.toby1907.str3ky.repository.GoalRepository
import com.toby1907.str3ky.repository.UserRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions

@OptIn(ExperimentalCoroutinesApi::class)
class CountdownTimerManagerTest {

    private lateinit var countdownTimerManager: CountdownTimerManager
    private val timerServiceManager: TimerServiceAdapter = mock()
    private val goalRepository: GoalRepository = mock()
    private val notificationAdapter: NotificationAdapter = mock()
    private val userRepository: UserRepository = mock()

    @Before
    fun setUp() {
        countdownTimerManager = CountdownTimerManager(
            timerServiceManager,
            goalRepository,
            notificationAdapter,
            userRepository
        )
    }

    @Test
    fun `cancelCountdown stops service and clears in-progress flag`() = runTest {
        countdownTimerManager.cancelCountdown()
        verify(timerServiceManager).stopTimerService()
        assertFalse(countdownTimerManager.isSessionInProgress.value)
    }

    @Test
    fun `cancelCountdown can skip stopping service`() = runTest {
        countdownTimerManager.cancelCountdown(stopService = false)
        verifyNoInteractions(timerServiceManager)
        assertFalse(countdownTimerManager.isSessionInProgress.value)
    }

    @Test
    fun `resetCountdown restores initial state`() = runTest {
        countdownTimerManager._sessionTotalDurationMillis.value = 5_000L
        countdownTimerManager.resetCountdown()

        assertEquals(Phase.FOCUS_SESSION, countdownTimerManager.currentPhase.value)
        assertEquals(TimerState.Initial, countdownTimerManager.timerState.value)
        assertFalse(countdownTimerManager.isCompleted.value)
        assertFalse(countdownTimerManager.isSessionInProgress.value)
        assertEquals(5_000L, countdownTimerManager.timeLeftInMillisFlow.value)
        verify(timerServiceManager).stopTimerService()
    }
}
