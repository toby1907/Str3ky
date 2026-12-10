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

    @Test
    fun `pauseCountdown updates state and clears in-progress flag`() = runTest {
        countdownTimerManager.timeLeftInMillisFlow.value = 12_000L
        countdownTimerManager.pauseCountdown()

        assertEquals(TimerState.Paused, countdownTimerManager.timerState.value)
        assertFalse(countdownTimerManager.isSessionInProgress.value)
    }

    @Test
    fun `resumeCountdown without callback preserves popUpLambda and can skip service start`() = runTest {
        var startedDuration = 0L
        var capturedTick: ((Long) -> Unit)? = null
        countdownTimerManager.countDownStarter = { duration, onTick, _ ->
            startedDuration = duration
            capturedTick = onTick
            {}
        }
        val originalCallback: (String, String) -> Unit = { _, _ -> }
        countdownTimerManager.popUpLambda = originalCallback
        countdownTimerManager.timeLeftInMillisFlow.value = 15_000L
        countdownTimerManager.pauseCountdown()

        countdownTimerManager.resumeCountdown(startService = false)

        assertEquals(TimerState.Running, countdownTimerManager.timerState.value)
        assertEquals(true, countdownTimerManager.isSessionInProgress.value)
        assertEquals(15_000L, startedDuration)
        assertEquals(originalCallback, countdownTimerManager.popUpLambda)
        capturedTick?.invoke(14_000L)
        assertEquals(14_000L, countdownTimerManager.timeLeftInMillisFlow.value)
        verifyNoInteractions(timerServiceManager)
    }

    @Test
    fun `resumeCountdown still resumes when startTimerService throws`() = runTest {
        var startedDuration = 0L
        countdownTimerManager.countDownStarter = { duration, _, _ ->
            startedDuration = duration
            {}
        }
        org.mockito.kotlin.whenever(timerServiceManager.startTimerService(false))
            .thenThrow(RuntimeException("Background FGS blocked"))
        countdownTimerManager.timeLeftInMillisFlow.value = 20_000L
        countdownTimerManager.pauseCountdown()

        countdownTimerManager.resumeCountdown(startService = true)

        assertEquals(TimerState.Running, countdownTimerManager.timerState.value)
        assertEquals(true, countdownTimerManager.isSessionInProgress.value)
        assertEquals(20_000L, startedDuration)
    }
}
