package com.toby1907.str3ky.core.notification

import android.app.Notification
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.ServiceCompat
import com.toby1907.str3ky.data.CombinedData
import com.toby1907.str3ky.data.CountdownTimerManager
import com.toby1907.str3ky.data.CountdownTimerManager.Phase
import com.toby1907.str3ky.data.TimerState
import com.toby1907.str3ky.di.ApplicationScope
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class TimerService : Service() {

    @Inject
    @ApplicationScope
    lateinit var serviceScope: CoroutineScope

    @Inject
    lateinit var notificationHelper: DefaultNotificationHelper

    @Inject
    lateinit var countdownTimerManager: CountdownTimerManager

    @Inject
    lateinit var timerStateCache: com.toby1907.str3ky.data.TimerServiceStateCache

    private var timerJob: Job? = null
    // Tracks whether startForeground() has been invoked for the current service lifecycle.
    @Volatile
    private var isForegroundStarted = false
    // When true, the next finished event received will be ignored. Used to avoid handling a stale
    // finished event when the user starts a fresh session immediately after completion.
    @Volatile
    private var suppressNextFinished = false

    private fun foregroundServiceTypeFlag(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }

    private fun buildCurrentNotificationSnapshot(): Notification {
        val latestCombined = (countdownTimerManager.combinedFlow as? StateFlow<*>)?.value as? CombinedData
        val goalId = countdownTimerManager.goalId.value
        val phase = countdownTimerManager.currentPhase.value
        val timeLeft = countdownTimerManager.timeLeftInMillisFlow.value
        val targetMillis = countdownTimerManager.currentTimeTargetInMillisFlow.value
        val goalTitle = countdownTimerManager._goalState.value.goal?.title
        val totalSessions = countdownTimerManager.totalFocusSetFlow.value.coerceAtLeast(1)
        val configuredDuration = countdownTimerManager.sessionDuration.value
        val progressDate = countdownTimerManager.progressDate.value
        val focusCompleted = latestCombined?.focusCompleted ?: 0
        val breakCompleted = latestCombined?.breakCompleted ?: 0
        val isRunning = (countdownTimerManager.timerState.value == TimerState.Running) && countdownTimerManager.sessionInProgress()

        return when {
            countdownTimerManager.timerState.value == TimerState.Initial ||
                countdownTimerManager.timerState.value == TimerState.Finished ||
                phase == Phase.COMPLETED -> {
                notificationHelper.getBaseTimerServiceNotification().build()
            }
            isRunning -> {
                notificationHelper.buildTimerServiceNotificationRich(
                    currentPhase = phase,
                    timeLeftInMillis = timeLeft,
                    targetTimeInMillis = targetMillis,
                    timerRunning = true,
                    goalId = goalId,
                    goalTitle = goalTitle,
                    totalSessions = totalSessions,
                    sessionDuration = configuredDuration,
                    progressDate = progressDate,
                    focusCompleted = focusCompleted,
                    breakCompleted = breakCompleted
                )
            }
            else -> {
                notificationHelper.buildResumeTimerNotificationRich(
                    currentPhase = phase,
                    timeLeftInMillis = timeLeft,
                    targetTimeInMillis = targetMillis,
                    goalId = goalId,
                    goalTitle = goalTitle,
                    sessionDuration = configuredDuration,
                    progressDate = progressDate,
                    focusCompleted = focusCompleted,
                    breakCompleted = breakCompleted,
                    totalSessions = totalSessions
                )
            }
        }
    }

    private fun promoteOrUpdateForegroundNotification(forceStartForeground: Boolean) {
        val notification = buildCurrentNotificationSnapshot()
        if (forceStartForeground || !isForegroundStarted) {
            ServiceCompat.startForeground(
                this,
                TIMER_SERVICE_NOTIFICATION_ID,
                notification,
                foregroundServiceTypeFlag()
            )
            isForegroundStarted = true
            notificationHelper.removeResumeTimerNotification()
        } else {
            notificationHelper.postTimerServiceNotification(notification)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action != null) {
            Log.d(TAG, "TimerService received action: $action")
            when (action) {
                ACTION_PAUSE -> {
                    try {
                        Log.d(TAG, "Notification action: pausing countdown")
                        countdownTimerManager.pauseCountdown()
                    } catch (e: Exception) {
                        Log.w(TAG, "Failed to handle pause action: ${e.message}")
                    }
                    promoteOrUpdateForegroundNotification(forceStartForeground = false)
                    ensureCollectorsStarted()
                    return START_NOT_STICKY
                }
                ACTION_RESUME -> {
                    try {
                        Log.d(TAG, "Notification action: resuming countdown")
                        // Preserve existing navigation callback and skip redundant startForegroundService
                        // since we are already inside TimerService and promoting foreground right here.
                        countdownTimerManager.resumeCountdown(startService = false)
                    } catch (e: Exception) {
                        Log.w(TAG, "Failed to handle resume action: ${e.message}")
                    }
                    // PendingIntent.getForegroundService requires startForeground() to be satisfied.
                    promoteOrUpdateForegroundNotification(forceStartForeground = true)
                    ensureCollectorsStarted()
                    return START_NOT_STICKY
                }
                ACTION_REFRESH_NOTIFICATION -> {
                    // If service is already running and collectors are active, do a quick refresh
                    // and return. If the service is not yet started, fall through so the startup
                    // path will call startForeground and set up collectors which will keep
                    // updating notifications regularly.
                    val serviceAlreadyRunning = timerJob != null && timerJob?.isActive == true
                    if (serviceAlreadyRunning) {
                        serviceScope.launch {
                            try {
                                val timerStates = countdownTimerManager.combinedFlow.first()
                                val isRunning = (countdownTimerManager.timerState.value == TimerState.Running) && countdownTimerManager.sessionInProgress()
                                val targetMillis = countdownTimerManager.currentTimeTargetInMillisFlow.value
                                val goalTitle = countdownTimerManager._goalState.value.goal?.title
                                val configuredDuration = countdownTimerManager.sessionDuration.value
                                if (isRunning) {
                                    notificationHelper.updateTimerServiceNotificationRich(
                                        currentPhase = timerStates.currentPhase,
                                        timeLeftInMillis = timerStates.timeLeftInMillis,
                                        targetTimeInMillis = targetMillis,
                                        timerRunning = true,
                                        goalId = timerStates.goalId,
                                        goalTitle = goalTitle,
                                        totalSessions = timerStates.totalFocusSet,
                                        sessionDuration = configuredDuration,
                                        progressDate = timerStates.progressDate,
                                        focusCompleted = timerStates.focusCompleted,
                                        breakCompleted = timerStates.breakCompleted
                                    )
                                } else if (countdownTimerManager.timerState.value == TimerState.Paused) {
                                    notificationHelper.showResumeTimerNotificationRich(
                                        currentPhase = timerStates.currentPhase,
                                        timeLeftInMillis = timerStates.timeLeftInMillis,
                                        targetTimeInMillis = targetMillis,
                                        goalId = timerStates.goalId,
                                        goalTitle = goalTitle,
                                        sessionDuration = configuredDuration,
                                        progressDate = timerStates.progressDate,
                                        focusCompleted = timerStates.focusCompleted,
                                        breakCompleted = timerStates.breakCompleted,
                                        totalSessions = timerStates.totalFocusSet.coerceAtLeast(1)
                                    )
                                }
                            } catch (e: Exception) {
                                Log.w(TAG, "Failed to refresh notification: ${e.message}")
                            }
                        }
                        return START_NOT_STICKY
                    }
                    // else: allow normal startup flow to run (startForeground + collectors)
                }
                ACTION_PIP_TOGGLE_PLAY_PAUSE -> {
                    try {
                        // If running -> pause, else resume
                        if (countdownTimerManager.timerState.value == TimerState.Running && countdownTimerManager.sessionInProgress()) {
                            Log.d(TAG, "PiP action: pausing countdown")
                            countdownTimerManager.pauseCountdown()
                        } else {
                            Log.d(TAG, "PiP action: resuming countdown")
                            countdownTimerManager.resumeCountdown(startService = false)
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "Failed to handle PIP toggle action: ${e.message}")
                    }
                    promoteOrUpdateForegroundNotification(forceStartForeground = false)
                    ensureCollectorsStarted()
                    return START_NOT_STICKY
                }
                ACTION_PIP_STOP -> {
                    Log.d(TAG, "PiP/Notification action: stop requested")
                    try {
                        handleStop()
                    } catch (e: Exception) {
                        Log.w(TAG, "Failed to handle PIP stop action: ${e.message}")
                    }
                    return START_NOT_STICKY
                }
            }
        }

        promoteOrUpdateForegroundNotification(forceStartForeground = true)
        ensureCollectorsStarted(restart = true)
        handleStart(intent)

        return START_NOT_STICKY
    }

    private fun ensureCollectorsStarted(restart: Boolean = false) {
        if (!restart && timerJob?.isActive == true) return
        timerJob?.cancel()
        timerJob = serviceScope.launch {
            // Collector A: observe combined timer data PLUS timerState and session-in-progress
            // so pause/resume transitions immediately update the notification even when ticks stop.
            launch {
                combine(
                    countdownTimerManager.combinedFlow,
                    countdownTimerManager.timerState,
                    countdownTimerManager.isSessionInProgress
                ) { timerStates, managerTimerState, inProgress ->
                    Triple(timerStates, managerTimerState, inProgress)
                }.collectLatest { (timerStates, managerTimerState, inProgress) ->
                    // Persist the latest timer state for restoration after process death
                    timerStateCache.updateTimerState(timerStates)

                    // Guard: if the manager already reports COMPLETED/Finished, do not post any
                    // running/resume service notifications — remove them instead. This prevents
                    // races where the service posts a stale running notification just after the
                    // manager transitioned to COMPLETED and posted the completed notification.
                    val managerCompletedFlag = try { countdownTimerManager.isCompleted.value } catch (e: Exception) { false }
                    if (managerTimerState == TimerState.Finished || managerCompletedFlag) {
                        Log.d(TAG, "Manager in Finished/Completed state; removing service/resume notifications and skipping update.")
                        notificationHelper.removeTimerServiceNotification()
                        notificationHelper.removeResumeTimerNotification()
                        return@collectLatest
                    }

                    // Consider the manager 'running' only when its timerState reports Running
                    // and the sessionInProgress flag is true. This reduces races where a
                    // very-late combinedFlow emission looks 'running' but the manager has
                    // already transitioned to Finished.
                    val isRunning = (managerTimerState == TimerState.Running) && inProgress

                    // Additional race guard: if the remaining time is very small (<= 1500ms)
                    // and the manager recently recorded a finished timestamp, skip posting
                    // the running notification to avoid the stale "Focus X/Y 0:01" case.
                    val lastFinished = try { countdownTimerManager.lastFinishedAt.value } catch (e: Exception) { 0L }
                    if (timerStates.timeLeftInMillis <= 1500L && lastFinished != 0L && kotlin.math.abs(System.currentTimeMillis() - lastFinished) < 3000L) {
                        Log.d(TAG, "Skipping service update because timeLeft=${timerStates.timeLeftInMillis} and lastFinished was $lastFinished")
                        notificationHelper.removeTimerServiceNotification()
                        notificationHelper.removeResumeTimerNotification()
                        return@collectLatest
                    }

                    val targetMillis = countdownTimerManager.currentTimeTargetInMillisFlow.value
                    val goalTitle = countdownTimerManager._goalState.value.goal?.title
                    val configuredDuration = countdownTimerManager.sessionDuration.value

                    if (isRunning) {
                        notificationHelper.updateTimerServiceNotificationRich(
                            currentPhase = timerStates.currentPhase,
                            timeLeftInMillis = timerStates.timeLeftInMillis,
                            targetTimeInMillis = targetMillis,
                            timerRunning = true,
                            goalId = timerStates.goalId,
                            goalTitle = goalTitle,
                            totalSessions = timerStates.totalFocusSet,
                            sessionDuration = configuredDuration,
                            progressDate = timerStates.progressDate,
                            focusCompleted = timerStates.focusCompleted,
                            breakCompleted = timerStates.breakCompleted
                        )
                        // Clear any stale legacy resume notification
                        notificationHelper.removeResumeTimerNotification()
                    } else {
                        // Do not show resume notification when the timer is in Initial state (e.g., after reset)
                        if (managerTimerState == TimerState.Initial) {
                            notificationHelper.removeTimerServiceNotification()
                            notificationHelper.removeResumeTimerNotification()
                        } else {
                            // Update the active foreground notification in-place to show Paused + Resume
                            notificationHelper.showResumeTimerNotificationRich(
                                currentPhase = timerStates.currentPhase,
                                timeLeftInMillis = timerStates.timeLeftInMillis,
                                targetTimeInMillis = targetMillis,
                                goalId = timerStates.goalId,
                                goalTitle = goalTitle,
                                sessionDuration = configuredDuration,
                                progressDate = timerStates.progressDate,
                                focusCompleted = timerStates.focusCompleted,
                                breakCompleted = timerStates.breakCompleted,
                                totalSessions = timerStates.totalFocusSet.coerceAtLeast(1)
                            )
                        }
                    }
                }
            }

            // Collector B: separate finished event handler to post completed notifications deterministically
            launch {
                countdownTimerManager.timerFinishedEvent.collectLatest { token ->
                    // If suppression was requested, ignore the first finished event and clear the flag
                    if (suppressNextFinished) {
                        Log.d(TAG, "Suppressing finished event token=$token due to suppressNextFinished")
                        suppressNextFinished = false
                        return@collectLatest
                    }

                    try {
                        Log.d(TAG, "Received timerFinishedEvent token=$token, manager.lastFinishedAt=${countdownTimerManager.lastFinishedAt.value}")

                        // Verify token matches manager's lastFinishedAt to avoid stale events
                        if (token != countdownTimerManager.lastFinishedAt.value) {
                            Log.w(TAG, "Finished token $token did not match manager.lastFinishedAt ${countdownTimerManager.lastFinishedAt.value}; ignoring")
                            return@collectLatest
                        }

                        // Wait briefly for the manager to set final completion flags to avoid races
                        var managerReportsFinished = countdownTimerManager.isCompleted.value || countdownTimerManager.timerState.value == TimerState.Finished
                        var attempts = 0
                        while (!managerReportsFinished && attempts < 10) {
                            delay(100)
                            managerReportsFinished = countdownTimerManager.isCompleted.value || countdownTimerManager.timerState.value == TimerState.Finished
                            attempts++
                        }

                        if (!managerReportsFinished) {
                            Log.w(TAG, "Finished event received but manager did not report final completion state after wait; skipping completed notification")
                            return@collectLatest
                        }

                        val goalId = countdownTimerManager.goalId.value
                        // Post completed notification whenever we have a valid goalId (don't gate on totalFocusSet)
                        if (goalId != -1) {
                            // If sessionInProgress lags for a moment, wait briefly instead of dropping the
                            // completed notification (which can leave a stale "Focus X/Y 0:01" notification).
                            var inProgress = countdownTimerManager.sessionInProgress()
                            var inProgressChecks = 0
                            while (inProgress && inProgressChecks < 10) {
                                delay(50)
                                inProgress = countdownTimerManager.sessionInProgress()
                                inProgressChecks++
                            }
                            if (inProgress) {
                                Log.w(TAG, "Manager still reports session in progress at finished token=$token after wait; continuing with completed notification")
                            }
                            Log.d(TAG, "Posting completed notification for goalId=$goalId token=$token")
                            val finishedPhase = countdownTimerManager.lastFinishedPhase.value ?: Phase.COMPLETED
                            notificationHelper.showTimerCompletedNotification(
                                finishedPhase = finishedPhase,
                                goalId = goalId,
                                progressDate = countdownTimerManager.progressDate.value,
                                sessionDuration = countdownTimerManager.sessionDuration.value.toLong()
                            )
                            // Ensure any running/resume notifications are removed to avoid stale UI
                            notificationHelper.removeTimerServiceNotification()
                            notificationHelper.removeResumeTimerNotification()
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "Error while handling finished event: ${e.message}")
                    }

                    // Clear persisted timer state so a subsequent fresh session doesn't reload completed state
                    try {
                        timerStateCache.clear()
                    } catch (e: Exception) {
                        Log.w(TAG, "Failed to clear timer state cache after finished event: ${e.message}")
                    }

                    // Stop the foreground service now that session reached COMPLETED
                    isForegroundStarted = false
                    ServiceCompat.stopForeground(this@TimerService, ServiceCompat.STOP_FOREGROUND_REMOVE)
                    stopSelf()
                }
            }
        }
    }

    private fun handleStart(intent: Intent?) {
        // Support an optional action to suppress the next finished event (helps avoid race with UI)
        val action = intent?.action
        if (action == ACTION_SUPPRESS_NEXT_FINISHED) {
            // Only suppress next finished if the manager actually reports a previous finished timestamp.
            // This prevents suppressing a legitimate finished event when starting fresh after clearing state.
            val last = try {
                countdownTimerManager.lastFinishedAt.value
            } catch (e: Exception) {
                0L
            }
            if (last != 0L) {
                Log.d(TAG, "handleStart: ACTION_SUPPRESS_NEXT_FINISHED received - will ignore next finished event (lastFinishedAt=$last)")
                suppressNextFinished = true
            } else {
                Log.d(TAG, "handleStart: ACTION_SUPPRESS_NEXT_FINISHED ignored - no previous finished timestamp")
            }
            // Clear any completed notification and cached state proactively
            try {
                timerStateCache.clear()
            } catch (e: Exception) {
                Log.w(TAG, "Failed to clear timer state cache on suppress action: ${e.message}")
            }
            notificationHelper.removeTimerCompletedNotification()
            // still continue to save state if extras are present
        }

        val goalId = intent?.getIntExtra(EXTRA_GOAL_ID, countdownTimerManager.goalId.value)
        val totalSessions = intent?.getIntExtra(EXTRA_TOTAL_SESSIONS, 0) ?: 0
        val sessionDuration = intent?.getIntExtra(EXTRA_SESSION_DURATION, 0) ?: 0
        val progressDate = intent?.getLongExtra(EXTRA_PROGRESS_DATE, 0) ?: 0
        timerStateCache.saveState(goalId ?: -1, totalSessions, sessionDuration, progressDate)
    }

    private fun handleStop() {
        timerJob?.cancel()
        isForegroundStarted = false
        countdownTimerManager.resetCountdown()
        timerStateCache.clear()
        notificationHelper.removeTimerServiceNotification()
        notificationHelper.removeResumeTimerNotification()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onBind(p0: Intent?): IBinder? {
        // This is a started (foreground) service; no binding provided.
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        isForegroundStarted = false
        timerJob?.cancel()
        notificationHelper.removeTimerServiceNotification()
        notificationHelper.removeResumeTimerNotification()
    }

    companion object {
        private const val TAG = "TimerService"

        const val EXTRA_GOAL_ID = "extra_goal_id"
        const val EXTRA_TOTAL_SESSIONS = "extra_total_sessions"
        const val EXTRA_SESSION_DURATION = "extra_session_duration"
        const val EXTRA_PROGRESS_DATE = "extra_progress_date"

        const val ACTION_PAUSE = "com.toby1907.str3ky.action.PAUSE"
        const val ACTION_RESUME = "com.toby1907.str3ky.action.RESUME"
        const val ACTION_SUPPRESS_NEXT_FINISHED = "com.toby1907.str3ky.action.SUPPRESS_NEXT_FINISHED"
        const val ACTION_PIP_TOGGLE_PLAY_PAUSE = "com.toby1907.str3ky.action.PIP_TOGGLE_PLAY_PAUSE"
        const val ACTION_PIP_STOP = "com.toby1907.str3ky.action.PIP_STOP"
        const val ACTION_REFRESH_NOTIFICATION = "com.toby1907.str3ky.action.REFRESH_NOTIFICATION"
    }
}















