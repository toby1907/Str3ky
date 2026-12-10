package com.toby1907.str3ky.repository

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import com.toby1907.str3ky.core.alarm.AlarmReceiver
import com.toby1907.str3ky.data.DayProgress
import com.toby1907.str3ky.data.Goal
import com.toby1907.str3ky.data.GoalDao
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import java.util.Calendar
import java.util.concurrent.Executors

class GoalRepositoryImpl @Inject constructor(private val goalDao: GoalDao, @ApplicationContext private val context: Context) :
    GoalRepository {

    private val SINGLE_EXECUTOR = Executors.newSingleThreadExecutor()
    fun executeThread(f: () -> Unit) {
        SINGLE_EXECUTOR.execute(f)
    }

    override fun getGoal(id: Int): Flow<Goal?> {
        return goalDao.getLetter(id)
    }

    override suspend  fun delete(goal: Goal) = executeThread {
        goalDao.delete(goal)
    }

    override suspend fun save(goal: Goal,callback: (Int) -> Unit) {
        SINGLE_EXECUTOR.execute {
            val id = goalDao.insert(goal)
            callback(id.toInt())
        }
    }

    override suspend fun update(goal: Goal) = executeThread {
        goalDao.update(goal)
    }

    override fun getAllGoals(): Flow<List<Goal>> {
        return goalDao.getAllLetters()
    }

    override fun getGoalsForUser(userId: Int): Flow<List<Goal>> {
        return goalDao.getGoalsForUser(userId)
    }


    private val _alarmPermissionNeeded = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val alarmPermissionNeeded: SharedFlow<Unit> = _alarmPermissionNeeded.asSharedFlow()
    companion object {
        const val GOAL_ID_EXTRA = "goalId"
        const val PROGRESS_DATE_EXTRA = "progressDate"
        const val EXTRA_REQUEST_POST_NOTIFICATIONS = "request_post_notifications"
    }
    override fun scheduleRemindersForGoal(goal: Goal, dayProgressList: List<DayProgress>) {
        if (goal.alarmTime == null) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val canUseExactAlarms = canScheduleExactAlarms(alarmManager)
        if (!canUseExactAlarms) {
            _alarmPermissionNeeded.tryEmit(Unit)
        }

        for (dayProgress in dayProgressList) {
            if (dayProgress.completed) continue
            scheduleReminder(goal, dayProgress, allowExact = canUseExactAlarms)
        }
    }

    private fun canScheduleExactAlarms(alarmManager: AlarmManager): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    private fun scheduleReminder(
        goal: Goal,
        dayProgress: DayProgress,
        allowExact: Boolean = canScheduleExactAlarms(context.getSystemService(Context.ALARM_SERVICE) as AlarmManager)
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val goalId = goal.id ?: return
        val triggerAt = resolveReminderTriggerAt(goal.alarmTime ?: return, dayProgress) ?: run {
            Log.d("GoalRepository", "Skipping past reminder for goalId=$goalId day=${dayProgress.date}")
            return
        }

        val intent = createReminderIntent(goalId, dayProgress.date)
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            generatePendingIntentId(goal, dayProgress),
            intent,
            flags
        )
        Log.d("GoalRepository", "Alarm scheduled (exact=$allowExact) for: ${Calendar.getInstance().apply { timeInMillis = triggerAt }.time}")
        try {
            if (allowExact) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAt,
                        pendingIntent
                    )
                } else {
                    alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        triggerAt,
                        pendingIntent
                    )
                }
            } else {
                scheduleInexactFallback(alarmManager, triggerAt, pendingIntent)
            }
        } catch (e: SecurityException) {
            Log.w("GoalRepository", "Exact alarm SecurityException, falling back to inexact alarm: ${e.message}")
            scheduleInexactFallback(alarmManager, triggerAt, pendingIntent)
        }
    }

    private fun scheduleInexactFallback(
        alarmManager: AlarmManager,
        triggerAt: Long,
        pendingIntent: PendingIntent
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                pendingIntent
            )
        } else {
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                pendingIntent
            )
        }
    }

    //remember to call this when you delete a goal or well goal is successful
    override fun cancelRemindersForGoal(goal: Goal, dayProgressList: List<DayProgress>) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE
        } else {
            PendingIntent.FLAG_NO_CREATE
        }

        for (dayProgress in dayProgressList) {
            val goalId = goal.id ?: continue
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                generatePendingIntentId(goal, dayProgress),
                createReminderIntent(goalId, dayProgress.date),
                flags
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
            }
        }
    }

    override fun cancelReminderForDayProgress(goal: Goal, dayProgress: DayProgress) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val goalId = goal.id ?: return
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE
        } else {
            PendingIntent.FLAG_NO_CREATE
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            generatePendingIntentId(goal, dayProgress),
            createReminderIntent(goalId, dayProgress.date),
            flags
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    private fun isActive(dayProgress: DayProgress): Boolean {
        val currentCalendar = Calendar.getInstance()
        val yourDateCalendar = Calendar.getInstance().apply { timeInMillis = dayProgress.date }

        val isActive = (currentCalendar.get(Calendar.YEAR) == yourDateCalendar.get(Calendar.YEAR)
                && currentCalendar.get(Calendar.MONTH) == yourDateCalendar.get(Calendar.MONTH)
                && currentCalendar.get(Calendar.DAY_OF_MONTH) == yourDateCalendar.get(Calendar.DAY_OF_MONTH))
        val showCheckMark = dayProgress.completed
        return isActive && !showCheckMark
    }

    private fun generatePendingIntentId(goal: Goal, dayProgress: DayProgress): Int {
        return ("goal-${goal.id}-day-${startOfDayMillis(dayProgress.date)}").hashCode()
    }

    fun rescheduleAllReminders() {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val allowExact = canScheduleExactAlarms(alarmManager)
        val goals = goalDao.getAllGoalsBlocking()
        goals.forEach { goal ->
            goal.progress.filter { !it.completed && goal.alarmTime != null }.forEach { dayProgress ->
                scheduleReminder(goal, dayProgress, allowExact = allowExact)
            }
        }
    }

    private fun createReminderIntent(goalId: Int, dayProgressDate: Long): Intent {
        return Intent(context, AlarmReceiver::class.java).apply {
            action = "com.toby1907.str3ky.REMINDER.$goalId.$dayProgressDate"
            data = Uri.parse("str3ky://reminder/$goalId/$dayProgressDate")
            putExtra(GOAL_ID_EXTRA, goalId)
            putExtra(PROGRESS_DATE_EXTRA, dayProgressDate)
        }
    }

    private fun resolveReminderTriggerAt(alarmTime: Long, dayProgress: DayProgress): Long? {
        val now = System.currentTimeMillis()
        val calendar = Calendar.getInstance().apply {
            timeInMillis = dayProgress.date
            val alarmCalendar = Calendar.getInstance().apply { timeInMillis = alarmTime }
            set(Calendar.HOUR_OF_DAY, alarmCalendar.get(Calendar.HOUR_OF_DAY))
            set(Calendar.MINUTE, alarmCalendar.get(Calendar.MINUTE))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return if (calendar.timeInMillis <= now) null else calendar.timeInMillis
    }

    private fun startOfDayMillis(millis: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = millis
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

}















