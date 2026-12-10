package com.toby1907.str3ky.use_case

import com.toby1907.str3ky.data.Goal
import com.toby1907.str3ky.repository.GoalRepository

class DeleteGoal(
    private val repository: GoalRepository
) {

    suspend operator fun invoke(note: Goal) {
        repository.delete(note)
    }
}















