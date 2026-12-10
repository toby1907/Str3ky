package com.toby1907.str3ky.core.alarm

import dagger.hilt.android.AndroidEntryPoint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.toby1907.str3ky.MainActivity
import com.toby1907.str3ky.R
import com.toby1907.str3ky.repository.GoalRepositoryImpl

@AndroidEntryPoint
class AlarmReceiver : BroadcastReceiver() {
    companion object {
        const val CHANNEL_ID = "reminder_channel"
        const val NOTIFICATION_ID = 100
    }

    override fun onReceive(context: Context, intent: Intent) {
        val goalId = intent.getIntExtra(GoalRepositoryImpl.GOAL_ID_EXTRA, -1)
        val progressDate = intent.getLongExtra(GoalRepositoryImpl.PROGRESS_DATE_EXTRA, 0L)
        if (goalId == -1) return
        createNotificationChannel(context)
        val notificationManager = NotificationManagerCompat.from(context)
        if (!notificationManager.areNotificationsEnabled()) {
            Log.d("AlarmReceiver", "Notifications disabled; skipping reminder for goalId=$goalId")
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            Log.d("AlarmReceiver", "POST_NOTIFICATIONS not granted; skipping reminder for goalId=$goalId")
            return
        }
        val notification = createNotification(context, goalId, progressDate)
        notificationManager.notify(goalId, notification.build())
    }

    private fun createNotification(context: Context, goalId: Int, progressDate: Long): NotificationCompat.Builder {
        val deepLink = Uri.parse("str3ky://progressscreen?goalId=${goalId}&progressDate=$progressDate")
        val openTimerIntent = Intent(
            Intent.ACTION_VIEW,
            deepLink,
            context,
            MainActivity::class.java
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context,
            goalId,
            openTimerIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val title = context.getString(R.string.reminder_title)
        val body = context.getString(R.string.reminder_body)
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.baseline_timer_24)
            .setColor(0xFFD9C76F.toInt())
            .setSubText("Daily Reminder")
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(pendingIntent)
            .addAction(
                R.drawable.play_arrow_fill1_wght400_grad0_opsz24,
                "Start Session",
                pendingIntent
            )
            .setAutoCancel(true)
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.reminder_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}















