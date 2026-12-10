package com.toby1907.str3ky.ui.add_challenge_screen

import com.toby1907.str3ky.data.DayOfWeek
import com.toby1907.str3ky.data.DayProgress
import com.toby1907.str3ky.data.Duration
import com.toby1907.str3ky.data.Goal
import com.toby1907.str3ky.data.Occurrence
import com.toby1907.str3ky.data.OccurrenceSelection

data class GoalScreenState(
    val goalName: String = "",
    val frequency: OccurrenceSelection =  OccurrenceSelection(Occurrence.DAILY, setOf(
        DayOfWeek.MONDAY,
        DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY,
        DayOfWeek.SATURDAY,
        DayOfWeek.SUNDAY,)),
    val durationInfo: Duration = Duration(isCompleted = false, countdownTime = 0.0),
    val alarmTime: Long? = null,
    val startDate: Long = System.currentTimeMillis(),
    val progress: List<DayProgress> = emptyList(),
    val noOfDays: Int = 30,
    val userId: Int = 0,
    val totalTime: Long = 30,
    val description: String = "",
    val focusTime: Long = 0L
)

data class GoalState(
    val goal:Goal? = null
)















