package com.toby1907.str3ky.core.notification

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.net.toUri
import com.toby1907.str3ky.MainActivity
import com.toby1907.str3ky.R
import com.toby1907.str3ky.core.notification.TimerService.Companion.EXTRA_GOAL_ID
import com.toby1907.str3ky.data.Achievement
import com.toby1907.str3ky.data.CountdownTimerManager
import com.toby1907.str3ky.formatMillisecondsToTimeString
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

private const val STR3KY_GOLD_COLOR = 0xFFD9C76F.toInt()
private const val STR3KY_GREEN_COLOR = 0xFF6EE7B7.toInt()

@Singleton
class DefaultNotificationHelper @Inject constructor(
    @ApplicationContext private val applicationContext: Context,
) : NotificationHelper {
    private val notificationManager = NotificationManagerCompat.from(applicationContext)

    private val pendingIntentFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    } else {
        PendingIntent.FLAG_UPDATE_CURRENT
    }

    init {
        createNotificationChannels()
    }

    override fun getBaseTimerServiceNotification() =
        NotificationCompat.Builder(applicationContext, TIMER_SERVICE_CHANNEL_ID)
            .setSmallIcon(R.drawable.baseline_timer_24)
            .setColor(STR3KY_GOLD_COLOR)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setOngoing(true)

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
    ) {
        updateTimerServiceNotificationRich(
            currentPhase = currentPhase,
            timeLeftInMillis = timeLeftInMillis,
            targetTimeInMillis = if (sessionDuration > 0) sessionDuration * 60_000L else 0L,
            timerRunning = timerRunning,
            goalId = goalId,
            goalTitle = null,
            totalSessions = totalSessions,
            sessionDuration = sessionDuration,
            progressDate = progressDate,
            focusCompleted = focusCompleted,
            breakCompleted = breakCompleted
        )
    }

    fun updateTimerServiceNotificationRich(
        currentPhase: CountdownTimerManager.Phase,
        timeLeftInMillis: Long,
        targetTimeInMillis: Long,
        timerRunning: Boolean,
        goalId: Int,
        goalTitle: String?,
        totalSessions: Int,
        sessionDuration: Int,
        progressDate: Long,
        focusCompleted: Int,
        breakCompleted: Int
    ) {
        Log.d(TAG, "updateTimerServiceNotification: phase=$currentPhase timeLeft=$timeLeftInMillis goalId=$goalId totalSessions=$totalSessions focusCompleted=$focusCompleted breakCompleted=$breakCompleted")
        val openTimerPendingIntent = buildSessionPendingIntent(
            goalId = goalId,
            totalSessions = totalSessions,
            sessionDuration = sessionDuration,
            progressDate = progressDate
        )

        val pauseActionIntent = getTimerNotificationActionIntent(
            currentPhase = currentPhase,
            timeLeftInMillis = timeLeftInMillis,
            timerRunning = timerRunning,
            focusCompleted = focusCompleted,
            breakCompleted = breakCompleted,
            goalId = goalId
        )
        val stopActionIntent = getStopServicePendingIntent()

        val safeTotalSessions = totalSessions.coerceAtLeast(1)
        val safeTotalBreaks = (safeTotalSessions - 1).coerceAtLeast(1)
        val isBreak = currentPhase == CountdownTimerManager.Phase.BREAK

        val phaseTag = when (currentPhase) {
            CountdownTimerManager.Phase.FOCUS_SESSION -> {
                val idx = (focusCompleted + if (timerRunning) 1 else 0).coerceIn(1, safeTotalSessions)
                "Focus $idx/$safeTotalSessions"
            }
            CountdownTimerManager.Phase.BREAK -> {
                val idx = (breakCompleted + if (timerRunning) 1 else 0).coerceIn(1, safeTotalBreaks)
                "Break $idx/$safeTotalBreaks"
            }
            else -> currentPhase.name
        }

        val cleanGoalTitle = goalTitle?.trim().takeIf { !it.isNullOrEmpty() }
        val bannerTitle = if (cleanGoalTitle != null) {
            "$cleanGoalTitle • $phaseTag"
        } else {
            "Str3ky • $phaseTag"
        }
        val formattedLeft = formatMillisecondsToTimeString(timeLeftInMillis.coerceAtLeast(0L))
        val bannerBody = if (isBreak) {
            "$formattedLeft left — breathe & recharge"
        } else {
            "$formattedLeft remaining"
        }

        val builder = getBaseTimerServiceNotification()
            .setColor(if (isBreak) STR3KY_GREEN_COLOR else STR3KY_GOLD_COLOR)
            .setSubText(if (isBreak) "Short Break" else "Focus Session")
            .setContentIntent(openTimerPendingIntent)
            .setContentTitle(bannerTitle)
            .setContentText(bannerBody)
            .addAction(
                R.drawable.pause_24,
                applicationContext.getString(R.string.pause),
                pauseActionIntent
            )
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                "Stop",
                stopActionIntent
            )

        if (targetTimeInMillis > 0L) {
            val maxSeconds = (targetTimeInMillis / 1000L).toInt().coerceAtLeast(1)
            val elapsedSeconds = ((targetTimeInMillis - timeLeftInMillis).coerceIn(0L, targetTimeInMillis) / 1000L).toInt()
            builder.setProgress(maxSeconds, elapsedSeconds, false)
        }

        if (ActivityCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        Log.d(TAG, "posting service notification id=$TIMER_SERVICE_NOTIFICATION_ID")
        notificationManager.notify(TIMER_SERVICE_NOTIFICATION_ID, builder.build())
    }

    override fun showResumeTimerNotification(
        currentPhase: CountdownTimerManager.Phase,
        timeLeftInMillis: Long,
        focusCompleted: Int,
        breakCompleted: Int,
        totalSessions: Int,
    ) {
        showResumeTimerNotificationRich(
            currentPhase = currentPhase,
            timeLeftInMillis = timeLeftInMillis,
            targetTimeInMillis = 0L,
            goalId = -1,
            goalTitle = null,
            sessionDuration = 0,
            progressDate = 0L,
            focusCompleted = focusCompleted,
            breakCompleted = breakCompleted,
            totalSessions = totalSessions
        )
    }

    fun showResumeTimerNotificationRich(
        currentPhase: CountdownTimerManager.Phase,
        timeLeftInMillis: Long,
        targetTimeInMillis: Long,
        goalId: Int,
        goalTitle: String?,
        sessionDuration: Int,
        progressDate: Long,
        focusCompleted: Int,
        breakCompleted: Int,
        totalSessions: Int,
    ) {
        // Do not show resume when completed
        if (currentPhase == CountdownTimerManager.Phase.COMPLETED) return

        val actionIntent = getTimerNotificationActionIntent(
            currentPhase = currentPhase,
            timeLeftInMillis = timeLeftInMillis,
            timerRunning = false,
            focusCompleted = focusCompleted,
            breakCompleted = breakCompleted,
            goalId = goalId
        )
        val stopActionIntent = getStopServicePendingIntent()
        val openPendingIntent = if (goalId != -1) {
            buildSessionPendingIntent(goalId, totalSessions, sessionDuration, progressDate)
        } else {
            val openAppIntent = Intent(applicationContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            }
            PendingIntent.getActivity(applicationContext, 10, openAppIntent, pendingIntentFlags)
        }

        val safeTotalSessions = totalSessions.coerceAtLeast(1)
        val safeTotalBreaks = (safeTotalSessions - 1).coerceAtLeast(1)
        val phaseTag = when (currentPhase) {
            CountdownTimerManager.Phase.FOCUS_SESSION -> {
                val idx = (focusCompleted + 1).coerceIn(1, safeTotalSessions)
                "Focus $idx/$safeTotalSessions"
            }
            CountdownTimerManager.Phase.BREAK -> {
                val idx = (breakCompleted + 1).coerceIn(1, safeTotalBreaks)
                "Break $idx/$safeTotalBreaks"
            }
            else -> currentPhase.name
        }

        val cleanGoalTitle = goalTitle?.trim().takeIf { !it.isNullOrEmpty() }
        val pausedTitle = if (cleanGoalTitle != null) {
            "$cleanGoalTitle • $phaseTag"
        } else {
            "$phaseTag • ${applicationContext.getString(R.string.paused)}"
        }
        val formattedLeft = formatMillisecondsToTimeString(timeLeftInMillis.coerceAtLeast(0L))

        val builder = getBaseTimerServiceNotification()
            .setOngoing(false)
            .setAutoCancel(false)
            .setSubText(applicationContext.getString(R.string.paused))
            .setContentIntent(openPendingIntent)
            .setContentTitle(pausedTitle)
            .setContentText("$formattedLeft left — tap Resume to continue")
            .addAction(
                R.drawable.play_arrow_fill1_wght400_grad0_opsz24,
                applicationContext.getString(R.string.resume),
                actionIntent
            )
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                "Stop",
                stopActionIntent
            )

        if (targetTimeInMillis > 0L) {
            val maxSeconds = (targetTimeInMillis / 1000L).toInt().coerceAtLeast(1)
            val elapsedSeconds = ((targetTimeInMillis - timeLeftInMillis).coerceIn(0L, targetTimeInMillis) / 1000L).toInt()
            builder.setProgress(maxSeconds, elapsedSeconds, false)
        }

        if (ActivityCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        Log.d(TAG, "posting resume notification id=$RESUME_TIMER_NOTIFICATION_ID")
        notificationManager.notify(RESUME_TIMER_NOTIFICATION_ID, builder.build())
    }

    private fun buildSessionPendingIntent(
        goalId: Int,
        totalSessions: Int,
        sessionDuration: Int,
        progressDate: Long
    ): PendingIntent {
        val deepLink = ("str3ky://sessionscreen?goalId=$goalId&totalSessions=$totalSessions&sessionDuration=$sessionDuration&progressDate=$progressDate").toUri()
        val openTimerIntent = Intent(
            Intent.ACTION_VIEW,
            deepLink,
            applicationContext,
            MainActivity::class.java
        )
        return PendingIntent.getActivity(
            applicationContext,
            0,
            openTimerIntent,
            pendingIntentFlags
        )
    }

    private fun getStopServicePendingIntent(): PendingIntent {
        val stopIntent = Intent(applicationContext, TimerService::class.java).apply {
            action = TimerService.ACTION_PIP_STOP
        }
        return PendingIntent.getService(
            applicationContext,
            99,
            stopIntent,
            pendingIntentFlags
        )
    }

    private fun getTimerNotificationActionIntent(
        currentPhase: CountdownTimerManager.Phase,
        timeLeftInMillis: Long,
        timerRunning: Boolean,
        focusCompleted: Int,
        breakCompleted: Int,
        goalId: Int = -1,
    ): PendingIntent {
        val broadcastIntent =
            Intent(applicationContext, TimerNotificationBroadcastReceiver::class.java).apply {
                putExtra(EXTRA_POMODORO_PHASE, currentPhase)
                putExtra(EXTRA_TIME_LEFT_IN_MILLIS, timeLeftInMillis)
                putExtra(EXTRA_TIMER_RUNNING, timerRunning)
                putExtra(EXTRA_FOCUS_COMPLETED, focusCompleted)
                putExtra(EXTRA_BREAK_COMPLETED, breakCompleted)
                putExtra(EXTRA_GOAL_ID, goalId)
            }
        val base = (goalId and 0xFFFF)
        val requestCode = base * 10 + if (timerRunning) 1 else 2
        Log.d(TAG, "getTimerNotificationActionIntent: phase=$currentPhase timeLeft=$timeLeftInMillis running=$timerRunning focusCompleted=$focusCompleted breakCompleted=$breakCompleted requestCode=$requestCode goalId=$goalId")
        return PendingIntent.getBroadcast(
            applicationContext,
            requestCode,
            broadcastIntent,
            pendingIntentFlags
        )
    }

    override fun showTimerCompletedNotification(
        finishedPhase: CountdownTimerManager.Phase,
        goalId: Int,
        progressDate: Long,
        sessionDuration: Long
    ) {
        Log.d(TAG, "showTimerCompletedNotification: finishedPhase=$finishedPhase goalId=$goalId progressDate=$progressDate sessionDuration=$sessionDuration")
        val title: Int
        val text: Int

        when (finishedPhase) {
            CountdownTimerManager.Phase.FOCUS_SESSION -> {
                title = R.string.pomodoro_completed_title
                text = R.string.pomodoro_completed_message
            }
            CountdownTimerManager.Phase.BREAK -> {
                title = R.string.break_over_title
                text = R.string.break_over_message
            }
            CountdownTimerManager.Phase.COMPLETED -> {
                title = R.string.pomodoro_completed_title
                text = R.string.pomodoro_completed_message
            }
        }

        val deepLink = ("str3ky://donescreen?goalId=$goalId&sessionDuration=$sessionDuration&progressDate=$progressDate").toUri()
        val openTimerIntent = Intent(
            Intent.ACTION_VIEW,
            deepLink,
            applicationContext,
            MainActivity::class.java
        )
        val openTimerPendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            openTimerIntent,
            pendingIntentFlags
        )
        val titleStr = applicationContext.getString(title)
        val bodyStr = applicationContext.getString(text)

        val timerCompletedNotification =
            NotificationCompat.Builder(applicationContext, TIMER_COMPLETED_CHANNEL_ID)
                .setSmallIcon(R.drawable.baseline_timer_24)
                .setColor(STR3KY_GREEN_COLOR)
                .setSubText("Session Complete")
                .setContentTitle(titleStr)
                .setContentText(bodyStr)
                .setStyle(NotificationCompat.BigTextStyle().bigText(bodyStr))
                .setCategory(NotificationCompat.CATEGORY_STATUS)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setContentIntent(openTimerPendingIntent)
                .addAction(
                    R.drawable.baseline_timer_24,
                    "View Summary",
                    openTimerPendingIntent
                )
                .setAutoCancel(true)
                .build()

        if (ActivityCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        Log.d(TAG, "posting completed notification id=$TIMER_COMPLETED_NOTIFICATION_ID")
        notificationManager.notify(TIMER_COMPLETED_NOTIFICATION_ID, timerCompletedNotification)
    }

    override fun showAchievementUnlockedNotification(achievement: Achievement) {
        Log.d(TAG, "showAchievementUnlockedNotification: ${achievement.name}")

        val title = applicationContext.getString(R.string.reward_unlocked)
        val body = "${achievement.name} — tap to view in your Trophy Cabinet."

        val deepLink = ("str3ky://achievements_screen").toUri()
        val openAchievementIntent = Intent(
            Intent.ACTION_VIEW,
            deepLink,
            applicationContext,
            MainActivity::class.java
        )
        val openPendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            openAchievementIntent,
            pendingIntentFlags
        )

        val notification = NotificationCompat.Builder(applicationContext, REWARD_UNLOCKED_CHANNEL_ID)
            .setSmallIcon(R.drawable.baseline_timer_24)
            .setColor(STR3KY_GOLD_COLOR)
            .setSubText("Trophy Unlocked")
            .setContentTitle(title)
            .setContentText(achievement.name)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(openPendingIntent)
            .addAction(
                R.drawable.baseline_timer_24,
                "View Trophies",
                openPendingIntent
            )
            .setAutoCancel(true)
            .build()

        if (ActivityCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val id = (achievement.name.hashCode() and Int.MAX_VALUE) % 100000
        Log.d(TAG, "posting achievement notification id=$id name=${achievement.name}")
        notificationManager.notify(id, notification)
    }

    override fun removeTimerServiceNotification() {
        Log.d(TAG, "removeTimerServiceNotification: id=$TIMER_SERVICE_NOTIFICATION_ID")
        notificationManager.cancel(TIMER_SERVICE_NOTIFICATION_ID)
    }

    override fun removeResumeTimerNotification() {
        Log.d(TAG, "removeResumeTimerNotification: id=$RESUME_TIMER_NOTIFICATION_ID")
        notificationManager.cancel(RESUME_TIMER_NOTIFICATION_ID)
    }

    override fun removeTimerCompletedNotification() {
        Log.d(TAG, "removeTimerCompletedNotification: id=$TIMER_COMPLETED_NOTIFICATION_ID")
        notificationManager.cancel(TIMER_COMPLETED_NOTIFICATION_ID)
    }

    private fun createNotificationChannels() {
        val timerServiceChannel = NotificationChannelCompat.Builder(
            TIMER_SERVICE_CHANNEL_ID,
            NotificationManagerCompat.IMPORTANCE_DEFAULT
        )
            .setName(applicationContext.getString(R.string.timer_service_channel_name))
            .setDescription(applicationContext.getString(R.string.timer_service_channel_description))
            .setSound(null, null)
            .build()

        val timerCompletedChannel = NotificationChannelCompat.Builder(
            TIMER_COMPLETED_CHANNEL_ID,
            NotificationManagerCompat.IMPORTANCE_HIGH
        )
            .setName(applicationContext.getString(R.string.timer_completed_channel_name))
            .setDescription(applicationContext.getString(R.string.timer_completed_channel_description))
            .build()

        val rewardUnlockedChannel = NotificationChannelCompat.Builder(
            REWARD_UNLOCKED_CHANNEL_ID,
            NotificationManagerCompat.IMPORTANCE_HIGH
        )
            .setName(applicationContext.getString(R.string.reward_unlocked_channel_name))
            .setDescription(applicationContext.getString(R.string.reward_unlocked_channel_description))
            .build()

        notificationManager.createNotificationChannelsCompat(
            listOf(
                timerServiceChannel,
                timerCompletedChannel,
                rewardUnlockedChannel,
            )
        )
    }
}

private const val TIMER_SERVICE_CHANNEL_ID = "timer_service_notification_channel"
private const val TIMER_COMPLETED_CHANNEL_ID = "timer_completed_notification_channel"
private const val REWARD_UNLOCKED_CHANNEL_ID = "reward_unlocked_notification_channel"
// Use the same ID as TimerService (123) to keep notifications consistent
const val TIMER_SERVICE_NOTIFICATION_ID = 123
const val RESUME_TIMER_NOTIFICATION_ID = -2
private const val TIMER_COMPLETED_NOTIFICATION_ID = -3
// Short logging tag to stay within Android Log limit (23 chars)
private const val TAG = "NotifHelper"
