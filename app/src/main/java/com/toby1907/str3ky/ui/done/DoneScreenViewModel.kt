package com.toby1907.str3ky.ui.done

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.toby1907.str3ky.data.Achievement
import com.toby1907.str3ky.data.CountdownTimerManager
import com.toby1907.str3ky.data.DayProgress
import com.toby1907.str3ky.repository.GoalRepositoryImpl
import com.toby1907.str3ky.repository.UserRepositoryImpl
import com.toby1907.str3ky.toStartOfDayMillis
import com.toby1907.str3ky.ui.add_challenge_screen.GoalScreenState
import com.toby1907.str3ky.ui.add_challenge_screen.GoalState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DoneScreenViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val goalRepository: GoalRepositoryImpl,
    private val userRepository: UserRepositoryImpl,
    private val countdownTimerManager: CountdownTimerManager
) : ViewModel() {

    private var currentGoalIdFlow = MutableStateFlow(-1)
    val currentGoalId: StateFlow<Int> = currentGoalIdFlow

    private val completedStreakFlow = MutableStateFlow(
        0
    )
    val completedStreak: StateFlow<Int> = completedStreakFlow

    private val _goalName = mutableStateOf(
        GoalScreenState()
    )

    private val _frequency = mutableStateOf(GoalScreenState())
    private val _focusTime = mutableStateOf(GoalScreenState())
    var sessionDurationState = mutableStateOf(0L)
        private set

    private val _goalCompleted = mutableStateOf(false)


    private val _progress = mutableStateOf(emptyList<DayProgress>())
    private val goalState = mutableStateOf(GoalState())
    // Expose goal state for UI
    val goal: State<GoalState> = goalState

    // New: expose unlocked achievements for UI banner
    private val _unlockedAchievements = MutableStateFlow<List<Achievement>>(emptyList())
    val unlockedAchievements: StateFlow<List<Achievement>> = _unlockedAchievements.asStateFlow()

    private var progressDateFlow = MutableStateFlow(0L)
    val progressDate = progressDateFlow
    private val dayHourSpentFlow = MutableStateFlow(
        0.0
    )
    val dayHourSpent: StateFlow<Double> = dayHourSpentFlow
    private var currentUserId: Int? = null

    init {

        viewModelScope.launch {
            userRepository.getUser().collect{ user ->
                currentUserId = user.firstOrNull()?.id

            }}

        // Listen for achievement unlock events from CountdownTimerManager
        viewModelScope.launch {
            countdownTimerManager.unlockedAchievementsEvent.collectLatest { list ->
                // publish to UI state so DoneScreen can show banners
                _unlockedAchievements.value = list
            }
        }

        savedStateHandle.get<Int>("goalId")?.let { goalId ->

            if (goalId != -1) {
                currentGoalIdFlow.value = goalId
                viewModelScope.launch {
                    goalRepository.getGoal(goalId).collect{ goal ->
                        if (goal!=null){
                            _goalName.value = _goalName.value.copy(goalName=goal.title)
                        }
                        if (goal!=null){
                            _frequency.value = _frequency.value.copy(frequency = goal.occurrence)
                        }
                        if (goal!=null){
                            _focusTime.value = _focusTime.value.copy(focusTime = goal.focusSet)
                        }

                        if (goal!=null){
                            _goalCompleted.value = goal.completed
                        }
                        if (goal!=null){
                            _progress.value = goal.progress

                          val streak = streakCalculator(goal.progress)
                            completedStreakFlow.value = streak
                        }
                        if (goal!=null){
                          goalState.value = goalState.value.copy(
                              goal = goal
                          )
                        }


                      if(goal != null)  {
                            currentUserId?.let { userId ->
                                updateUserLongestStreakIfNeeded(userId, goal.progress)
                            }
                        }



                    }
                }

            }
        }
        savedStateHandle.get<Long>("sessionCompleted")?.let {sessionDuration->
            if (sessionDuration != 0L) {
sessionDurationState.value = sessionDuration
            }
        }
        savedStateHandle.get<Long>("progressDate")?.let { date ->
            if (date != 0L) {
                progressDate.value = date
               if (currentGoalId.value != -1) {
                    viewModelScope.launch {
                        goalRepository.getGoal(currentGoalId.value).collect { goal ->
                            if (goal != null) {
                                val targetDayStart = progressDate.value.toStartOfDayMillis()
                                val matchingDay = goal.progress.find {
                                    it.date == progressDate.value || it.date.toStartOfDayMillis() == targetDayStart
                                }
                                dayHourSpentFlow.value = matchingDay?.hoursSpent ?: 0.0
                            }

                            if (goal != null) {
                                Log.d("dayHourSpentGoal", "${   goal.progress.find { it.date == progressDate.value }}")
                            }
                        }

                    }
                }
                Log.d("dayHourSpent", "${date},${currentGoalId.value}")
            }
        }
    }


    private fun streakCalculator(dayProgress: List<DayProgress>): Int {
        val sortedList = dayProgress.sortedBy { it.date }

        var currentStreak = 0
        var maxStreak = 0

        for (i in sortedList.indices) {
            if (sortedList[i].completed) {
                currentStreak++
                maxStreak = maxOf(maxStreak, currentStreak) // Update max streak
            } else {
                currentStreak = 0
            }
        }

        return maxStreak
    }


    private fun updateUserLongestStreakIfNeeded(userId: Int, allUserGoalsProgress: List<DayProgress>) {
        viewModelScope.launch {
            try {
                // 1. Get the current User object
                // Assuming userRepository.getUserById() returns a Flow<User?>
                val currentUser = userRepository.getUser().first().firstOrNull()

                if (currentUser == null) {
                    Log.e("StreakUpdate", "User not found with ID: $userId")
                    return@launch
                }

                // 2. Call your streakCalculator function
                // This assumes your streakCalculator should operate on the combined progress
                // of all goals if the longestStreak is a global user property.
                // If longestStreak is per-goal, then you'd pass the specific goal's progress.
                val calculatedMaxStreak = streakCalculator(allUserGoalsProgress)
                Log.d("StreakUpdate", "Calculated max streak for user $userId: $calculatedMaxStreak")

                // 3. Compare and update if the new streak is longer
                if (calculatedMaxStreak > currentUser.longestStreak) {
                    val updatedUser = currentUser.copy(longestStreak = calculatedMaxStreak)
                    Log.d(
                        "StreakUpdate",
                        "Updating user $userId longest streak from ${currentUser.longestStreak} to $calculatedMaxStreak"
                    )

                    // 4. Save the updated User object
                    userRepository.update(updatedUser) // Assumes updateUser is a suspend function
                    Log.d("StreakUpdate", "User $userId longest streak persisted.")

                    // Optionally, you might want to trigger achievement checks here
                    // checkAndUnlockAchievements(updatedUser)
                } else {
                    Log.d(
                        "StreakUpdate",
                        "No update needed for user $userId longest streak. Current: ${currentUser.longestStreak}, Calculated: $calculatedMaxStreak"
                    )
                }

            }catch (e: Exception) {
                Log.e("StreakUpdate", "Error updating longest streak for user $userId: ${e.message}", e)
            }
        }
    }

}















