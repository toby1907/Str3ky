package com.toby1907.str3ky.use_case

import com.toby1907.str3ky.data.Goal
import com.toby1907.str3ky.repository.GoalRepository
import com.toby1907.str3ky.use_case.util.GoalOrder
import com.toby1907.str3ky.use_case.util.OrderType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetGoals(
    private val repository: GoalRepository
) {

    operator fun invoke(
        goalOrder: GoalOrder = GoalOrder.Date(OrderType.Descending),
        userId: Int,
    ): Flow<List<Goal>> {

        return repository.getGoalsForUser(userId).map { goals ->
            when (goalOrder.orderType) {
                is OrderType.Ascending -> {
                    when (goalOrder) {
                        is GoalOrder.Title -> goals.sortedBy { it.title.lowercase() }
                        is GoalOrder.Date -> goals.sortedBy { it.startDate }
                        is GoalOrder.Color -> goals.sortedBy { it.color }
                    }
                }

                is OrderType.Descending -> {
                    when (goalOrder) {
                        is GoalOrder.Title -> goals.sortedByDescending { it.title.lowercase() }
                        is GoalOrder.Date -> goals.sortedByDescending { it.startDate }
                        is GoalOrder.Color -> goals.sortedByDescending { it.color }
                    }
                }
            }
        }
    }
}
















