package com.example.str3ky.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.str3ky.data.CountdownTimerManager.Phase
import com.example.str3ky.theme.BabyBlue
import com.example.str3ky.theme.LightGreen
import com.example.str3ky.theme.RedOrange
import com.example.str3ky.theme.RedPink
import com.example.str3ky.theme.Violet
import com.florianwalther.incentivetimer.core.ui.IconKey
import com.florianwalther.incentivetimer.core.ui.defaultRewardIconKey
import java.time.DayOfWeek

@Entity(tableName = "goal")
data class Goal(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "goal_id")
    var id: Int? = null,
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "Description") val description: String,
    @ColumnInfo(name = "duration") val durationInfo: Duration,
    @ColumnInfo(name = "occurrence") val occurrence: OccurrenceSelection,
    @ColumnInfo(name = "alarm_time") val alarmTime: Long?,
    @ColumnInfo(name = "start_date") val startDate: Long,
    @ColumnInfo(name = "progress") var progress: List<DayProgress>,
    @ColumnInfo(name = "color") var color: Int,
    @ColumnInfo(name = "completed") var completed: Boolean,
    @ColumnInfo(name = "focus_time") var focusSet: Long = 0L,
    @ColumnInfo(name = "no_of_days") var noOfDays: Int,
    @ColumnInfo(name = "user_id") val userId: Int
) {
    companion object {
        val goalColors = listOf(RedOrange, LightGreen, Violet, BabyBlue, RedPink)
        val no_of_days = listOf(7, 14, 30, 60, 100)
    }
}

class InvalidGoalException(message: String) : Exception(message)

enum class Occurrence {
    DAILY,
    DAILY_WITHOUT_WEEKEND,
    CUSTOM
}

enum class DayOfWeek {
    MONDAY,
    TUESDAY,
    WEDNESDAY,
    THURSDAY,
    FRIDAY,
    SATURDAY,
    SUNDAY
}

data class OccurrenceSelection(
    val dayOption: Occurrence,
    val selectedDays: Set<com.example.str3ky.data.DayOfWeek>
)

data class DayProgress(
    var date: Long, // date in milliseconds
    var completed: Boolean, // whether the goal was completed on this day
    var hoursSpent: Double,
)

data class Duration(
    val isCompleted: Boolean,
    var countdownTime: Double
)

@Entity(tableName = "user_table")
data class User(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "user_id") var id: Int? = null,
    @ColumnInfo(name = "total_hours_spent") val totalHoursSpent: Double,
    @ColumnInfo(name = "achievements_unlocked") val achievementsUnlocked: List<Achievement>,
    @ColumnInfo(name = "longest_streak") val longestStreak:Int,
    @ColumnInfo(name = "current_streak") val currentStreak: Int = 0,
    @ColumnInfo(name = "last_completed_date") val lastCompletedDate: Long = 0L,
    // Other user-specific fields
)
{
    companion object {
        val DEFAULT = Achievement(
            name = "",
            chanceInPercent = 10,
            iconKey = defaultRewardIconKey
        )
    }
}
data class Achievement(
    val achievementId: String? = null,
    val name: String,
    val chanceInPercent: Int,
    val iconKey: IconKey,
    val isUnlocked: Boolean = false,
    val isSeen: Boolean = false,
    val daysRemaining: Int? = null, // Nullable for streak-based achievements
    val hoursRemaining: Int? = null, // Nullable for time-based achievements
    val description: String = "", // Optional description for dialogs
    val badgeDrawableRes: Int? = null, // optional drawable resource for badge background
    val lottieRes: Int? = null // optional lottie animation resource for per-badge animation
    )

data class CombinedData(
    val totalFocusSet: Int,
    val currentPhase: Phase, // Assuming Phase is an enum
   val timeLeftInMillis: Long,
    val goalId: Int ,
  val  progressDate:Long,
    val focusCompleted: Int = 0,
    val breakCompleted: Int = 0
) {
    companion object {
        val EMPTY = CombinedData(
            totalFocusSet = 0,
            // Default to FOCUS_SESSION so empty state won't immediately trigger COMPLETED notifications
            currentPhase = Phase.FOCUS_SESSION,
            timeLeftInMillis = 0L,
            goalId = -1,
            progressDate = 0L,
            focusCompleted = 0,
            breakCompleted = 0
        )
    }
}

enum class TimerActions{
    START,STOP,PAUSE,CANCEL,COMPLETED
}















