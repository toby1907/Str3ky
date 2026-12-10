package com.toby1907.str3ky.ui.add_challenge_screen

import com.toby1907.str3ky.data.DayOfWeek
import com.toby1907.str3ky.data.DayProgress
import com.toby1907.str3ky.data.Duration
import com.toby1907.str3ky.data.Goal
import com.toby1907.str3ky.data.Occurrence
import com.toby1907.str3ky.data.OccurrenceSelection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class AddChallengeProgressMergeTest {

    @Test
    fun `mapCalendarDayToGoalDay maps calendar constants correctly`() {
        assertEquals(DayOfWeek.SUNDAY, mapCalendarDayToGoalDay(Calendar.SUNDAY))
        assertEquals(DayOfWeek.MONDAY, mapCalendarDayToGoalDay(Calendar.MONDAY))
        assertEquals(DayOfWeek.TUESDAY, mapCalendarDayToGoalDay(Calendar.TUESDAY))
        assertEquals(DayOfWeek.WEDNESDAY, mapCalendarDayToGoalDay(Calendar.WEDNESDAY))
        assertEquals(DayOfWeek.THURSDAY, mapCalendarDayToGoalDay(Calendar.THURSDAY))
        assertEquals(DayOfWeek.FRIDAY, mapCalendarDayToGoalDay(Calendar.FRIDAY))
        assertEquals(DayOfWeek.SATURDAY, mapCalendarDayToGoalDay(Calendar.SATURDAY))
    }

    @Test
    fun `mergeEditedProgress preserves completed and past history while rebuilding future`() {
        val pastDay = dayStartMillis(2026, Calendar.JANUARY, 2)
        val completedDay = dayStartMillis(2026, Calendar.JANUARY, 3)
        val futureDayOne = dayStartMillis(2026, Calendar.JANUARY, 4)
        val futureDayTwo = dayStartMillis(2026, Calendar.JANUARY, 5)

        val existing = listOf(
            DayProgress(date = pastDay, completed = false, hoursSpent = 0.2),
            DayProgress(date = completedDay, completed = true, hoursSpent = 1.5),
            DayProgress(date = futureDayOne, completed = false, hoursSpent = 0.6)
        )
        val regenerated = listOf(
            DayProgress(date = completedDay, completed = false, hoursSpent = 0.0),
            DayProgress(date = futureDayOne, completed = false, hoursSpent = 0.0),
            DayProgress(date = futureDayTwo, completed = false, hoursSpent = 0.0)
        )

        val merged = mergeEditedProgress(
            existingProgress = existing,
            regeneratedProgress = regenerated,
            nowMillis = futureDayOne
        )

        val mergedPast = merged.first { it.date == pastDay }
        val mergedCompleted = merged.first { it.date == completedDay }
        val mergedFutureOne = merged.first { it.date == futureDayOne }
        val mergedFutureTwo = merged.first { it.date == futureDayTwo }

        assertFalse(mergedPast.completed)
        assertEquals(0.2, mergedPast.hoursSpent, 0.0001)

        assertTrue(mergedCompleted.completed)
        assertEquals(1.5, mergedCompleted.hoursSpent, 0.0001)

        assertFalse(mergedFutureOne.completed)
        assertEquals(0.6, mergedFutureOne.hoursSpent, 0.0001)

        assertFalse(mergedFutureTwo.completed)
        assertEquals(0.0, mergedFutureTwo.hoursSpent, 0.0001)
    }

    @Test
    fun `hasProgressPlanChanged detects schedule changes`() {
        val goal = Goal(
            id = 1,
            title = "Read",
            description = "desc",
            durationInfo = Duration(isCompleted = false, countdownTime = 0.0),
            occurrence = OccurrenceSelection(Occurrence.DAILY, DayOfWeek.entries.toSet()),
            alarmTime = null,
            startDate = dayStartMillis(2026, Calendar.JANUARY, 3),
            progress = emptyList(),
            color = 0,
            completed = false,
            focusSet = 0L,
            noOfDays = 7,
            userId = 1
        )

        assertFalse(
            hasProgressPlanChanged(
                existingGoal = goal,
                newNoOfDays = 7,
                newOccurrence = goal.occurrence,
                newStartDate = goal.startDate
            )
        )

        assertTrue(
            hasProgressPlanChanged(
                existingGoal = goal,
                newNoOfDays = 14,
                newOccurrence = goal.occurrence,
                newStartDate = goal.startDate
            )
        )
    }

    private fun dayStartMillis(year: Int, month: Int, dayOfMonth: Int): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, month)
        cal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
