package com.toby1907.str3ky

import com.toby1907.str3ky.data.DayOfWeek.*
import java.util.Calendar
import java.util.concurrent.TimeUnit

fun minutesToMilliseconds(minutes: Int): Long {
    return TimeUnit.MINUTES.toMillis(minutes.toLong())
}

fun millisecondsToMinutes(milliseconds: Long): Int {
    return TimeUnit.MILLISECONDS.toMinutes(milliseconds).toInt()
}

fun minutesToHours(minutes: Long): Double {
    return minutes.toDouble() / 60
}
fun Long.toStartOfDayMillis(): Long {
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = this // Set the calendar to the given timestamp
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    return calendar.timeInMillis

}

fun getDayOfWeek(abbreviation: String): com.toby1907.str3ky.data.DayOfWeek {
    return when (abbreviation) {
        "Mon" -> MONDAY
        "Tue" -> TUESDAY
        "Wed" -> WEDNESDAY
        "Thu" -> THURSDAY
        "Fri" -> FRIDAY
        "Sat" -> SATURDAY
        "Sun" -> SUNDAY
        else -> throw IllegalArgumentException("Invalid day abbreviation: $abbreviation")
    }
}

fun getAbbreviation(dayOfWeek: com.toby1907.str3ky.data.DayOfWeek): String {
    return when (dayOfWeek) {
        MONDAY -> "Mon"
        TUESDAY -> "Tue"
        WEDNESDAY -> "Wed"
        THURSDAY -> "Thu"
        FRIDAY -> "Fri"
        SATURDAY -> "Sat"
        SUNDAY -> "Sun"
    }

}
fun convertCalendarDayOfWeekToStrings(dayInt:Int): String{
    return when (dayInt) {
        1 ->"Sun"
        2  ->"Mon"
        3 ->"Tue"
        4 -> "Wed"
        5 ->"Thu"
        6 -> "Fri"
        7->  "Sat"
        else -> ""
    }
}

fun convertToDayOfWeekSet(dayAbbreviations: List<String>): Set<com.toby1907.str3ky.data.DayOfWeek> {
    return dayAbbreviations.map { getDayOfWeek(it) }.toSet()
}


fun formatMillisecondsToTimeString(
    milliseconds: Long,
    showHoursWithoutSeconds: Boolean = false
): String {
    val secondsAdjusted = (milliseconds + 999) / 1000
    val s = secondsAdjusted % 60
    val m = (secondsAdjusted / 60) % 60
    val h = secondsAdjusted / (60 * 60)
    return if (h < 1) {
        if (!showHoursWithoutSeconds) {
            String.format("%d:%02d", m, s)
        } else {
            String.format("%d:%02d", 0, m)
        }
    } else {
        if (!showHoursWithoutSeconds) {
            String.format("%d:%02d:%02d", h, m, s)
        } else {
            String.format("%d:%02d", h, m)
        }
    }
}

fun formatMinutesToTimeString(minutes: Int, showHoursWithoutSeconds: Boolean = false): String =
    formatMillisecondsToTimeString(minutesToMilliseconds(minutes), showHoursWithoutSeconds)


/*
fun Int.minutesToMilliseconds(): Long = this * 60_000L

fun Long.millisecondsToMinutes(): Int = (this / 60_000L).toInt()
*/
fun Long.toMinutes(): Long {
    return this / 60000
}

fun Double.toMinutes(): Long {
    if (this < 0.0) return 0L
    return (this * 60.0).toLong()
}

// New helper: map total minutes to recommended sessions & breaks
fun computeSessionsAndBreaksForTotalMinutes(minutes: Int): Pair<Int, Int> {
    val clamped = minutes.coerceIn(10, 240)
    return when (clamped) {
        in 10..25 -> Pair(1, 0)
        in 26..50 -> Pair(2, 1)
        in 51..79 -> Pair(3, 2)
        in 80..119 -> Pair(4, 3)
        in 120..149 -> Pair(5, 4)
        in 150..179 -> Pair(6, 5)
        in 180..209 -> Pair(7, 6)
        in 210..240 -> Pair(8, 7)
        else -> Pair(1, 0)
    }
}
















