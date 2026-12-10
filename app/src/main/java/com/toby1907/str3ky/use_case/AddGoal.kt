package com.toby1907.str3ky.use_case

import com.toby1907.str3ky.data.Goal
import com.toby1907.str3ky.data.InvalidGoalException
import com.toby1907.str3ky.repository.GoalRepository

class AddGoal(
    private val repository: GoalRepository
) {

    @Throws(InvalidGoalException::class)
    suspend operator fun invoke(goal: Goal) {
        if (goal.title.isBlank()) {
            throw InvalidGoalException("The challenge title can't be empty.")
        }
        repository.save(goal) { goalId ->
            goal.id = goalId
        }
    }
}















