package com.toby1907.str3ky.repository

import com.toby1907.str3ky.data.DayProgress
import com.toby1907.str3ky.data.Goal
import kotlinx.coroutines.flow.Flow

interface GoalRepository {
    fun getGoal(id: Int): Flow<Goal?>
    suspend fun delete(goal: Goal)
    suspend fun save(goal: Goal, callback: (Int) -> Unit)
    suspend fun update(goal: Goal)
    fun getAllGoals(): Flow<List<Goal>>
    fun getGoalsForUser(userId: Int): Flow<List<Goal>>

    // Reminder/Alarm management - implemented by GoalRepositoryImpl
    fun scheduleRemindersForGoal(goal: Goal, dayProgressList: List<DayProgress>)
    fun cancelRemindersForGoal(goal: Goal, dayProgressList: List<DayProgress>)
    fun cancelReminderForDayProgress(goal: Goal, dayProgress: DayProgress)
}
















