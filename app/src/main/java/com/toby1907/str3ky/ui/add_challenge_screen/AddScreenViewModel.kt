package com.toby1907.str3ky.ui.add_challenge_screen

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.toby1907.str3ky.convertToDayOfWeekSet
import com.toby1907.str3ky.data.DayOfWeek
import com.toby1907.str3ky.data.DayProgress
import com.toby1907.str3ky.data.Goal
import com.toby1907.str3ky.data.InvalidGoalException
import com.toby1907.str3ky.data.Occurrence
import com.toby1907.str3ky.data.OccurrenceSelection
import com.toby1907.str3ky.getAbbreviation
import com.toby1907.str3ky.minutesToMilliseconds
import com.toby1907.str3ky.repository.GoalRepositoryImpl
import com.toby1907.str3ky.repository.UserRepositoryImpl
import com.toby1907.str3ky.ui.snackbar.SnackbarController
import com.toby1907.str3ky.ui.snackbar.SnackbarEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject


@HiltViewModel
class AddScreenViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val goalRepository: GoalRepositoryImpl,
    private val userRepository: UserRepositoryImpl
) : ViewModel() {
    private val defaultSelectedDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    private val defaultFrequency = OccurrenceSelection(
        Occurrence.DAILY,
        setOf(
            DayOfWeek.MONDAY,
            DayOfWeek.TUESDAY,
            DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY,
            DayOfWeek.FRIDAY,
            DayOfWeek.SATURDAY,
            DayOfWeek.SUNDAY
        )
    )

    private var currentGoalId: Int? = null
    private var userId = mutableStateOf(0)

    private val _goalName = mutableStateOf(GoalScreenState())
    private val _frequency = mutableStateOf(GoalScreenState())
    private val _focusTime = mutableStateOf(GoalScreenState())
    private val _durationInfo = mutableStateOf(GoalScreenState())
    private val _alarmTime = mutableStateOf(GoalScreenState())
    private val _startDate = mutableStateOf(GoalScreenState())
    private val _goalState = mutableStateOf(GoalState())
    private val _goalColor = mutableIntStateOf(Goal.goalColors.random().toArgb())
    private var initialDraftColor: Int = _goalColor.intValue

    private val _goalCompleted = mutableStateOf(false)

    private val _eventFlow = MutableSharedFlow<UiEvent>()

    private val _progress = mutableStateOf(emptyList<DayProgress>())
    private val _noOfDays = mutableStateOf(GoalScreenState())
    private val _selectedDays = mutableStateOf(defaultSelectedDays)
    private  val _description = mutableStateOf(GoalScreenState())
    private val _isEditing = mutableStateOf(false)


    val goalName: State<GoalScreenState> = _goalName
    val frequency: State<GoalScreenState> = _frequency
    val focusTime: State<GoalScreenState> = _focusTime
    val alarmTime: State<GoalScreenState> = _alarmTime
    val startDate: State<GoalScreenState> = _startDate
    val goalState: State<GoalState> = _goalState
    val goalColor: State<Int> = _goalColor
    val progress: State<List<DayProgress>> = _progress
    val goalCompleted: State<Boolean> = _goalCompleted
    val noOfDays: State<GoalScreenState> = _noOfDays
    val eventFlow = _eventFlow.asSharedFlow()
    val selectedDays: State<List<String>> = _selectedDays
    val description: State<GoalScreenState> = _description
    val durationInfo: State<GoalScreenState> = _durationInfo
    val isEditing: State<Boolean> = _isEditing


    private var recentlyGoal: Goal? = null


    init {
        savedStateHandle.get<Int>("goalId")?.let { goalId ->

            if (goalId != -1) {
                Log.d("Goal","$goalId")
                viewModelScope.launch {
                    goalRepository.getGoal(goalId).collect { goal ->
                        _goalState.value = goalState.value.copy(goal = goal)
                        if (goal != null) {
                            currentGoalId = goal.id
                        }
                        if (goal != null) {
                            _goalName.value = _goalName.value.copy(goalName = goal.title)
                        }
                        if (goal != null) {
                            _frequency.value = _frequency.value.copy(frequency = goal.occurrence)
                        }
                        if (goal != null) {
                            _focusTime.value = _focusTime.value.copy(focusTime = goal.focusSet)
                        }
                        if (goal != null) {
                            _alarmTime.value = _alarmTime.value.copy(alarmTime = goal.alarmTime)
                        }
                        if (goal != null) {
                            _startDate.value = _startDate.value.copy(startDate = goal.startDate)
                        }
                        if (goal != null) {
                            _goalColor.intValue = goal.color
                        }
                        if (goal != null) {
                            _goalCompleted.value = goal.completed
                        }
                        if (goal != null) {
                            userId.value = goal.userId
                        }
                        if (goal != null) {
                            _description.value = _description.value.copy(description = goal.description)
                        }


                    }

                }

            }


        }
        viewModelScope.launch {
            val user = userRepository.ensureDefaultUser()
            user.id?.let { id ->
                userId.value = id
            }
        }
    }


    fun onEvent(event: AddChallengeEvent) {

        when (event) {

            is AddChallengeEvent.EnteredName -> {
                _goalName.value = _goalName.value.copy(
                    goalName = event.value
                )
            }

            is AddChallengeEvent.AlarmTime -> {
                _alarmTime.value = _alarmTime.value.copy(
                    alarmTime = event.time
                )
            }

            is AddChallengeEvent.ChangeColor -> {
                _goalColor.intValue = event.color
            }

            is AddChallengeEvent.Completed -> {
                _goalCompleted.value = event.completed
            }

            is AddChallengeEvent.DeleteGoal -> {
                /*  viewModelScope.launch {
                      event.goal?.let { goalRepository.delete(it) }
                      recentlyGoal = event.goal
                  }*/
            }

            is AddChallengeEvent.EnteredDate -> {
                _startDate.value = _startDate.value.copy(
                    startDate = event.value
                )
            }

            is AddChallengeEvent.Error -> {
                viewModelScope.launch {
                    _eventFlow.emit(
                        UiEvent.ShowSnackbar(event.message)
                    )
                }

            }

            is AddChallengeEvent.FocusTime -> {
                _focusTime.value = _focusTime.value.copy(
                    focusTime = event.focusDuration
                )
            }

            is AddChallengeEvent.Frequency -> {
                _frequency.value = _frequency.value.copy(
                    frequency = event.frequency
                )
                _selectedDays.value = _frequency.value.frequency.selectedDays.map {
                    getAbbreviation(it)
                }
            }

            AddChallengeEvent.SaveNote -> {
                viewModelScope.launch {
                    try {
                        val selectedDaySet = convertToDayOfWeekSet(selectedDays.value).toList()
                        val generatedProgress = generateProgress(
                            noOfDays = noOfDays.value.noOfDays,
                            selectedDays = selectedDaySet,
                            startDateMillis = startDate.value.startDate
                        )
                        val isEditing = currentGoalId != null
                        val existingGoalSnapshot = goalState.value.goal
                        val progressList = when {
                            isEditing && existingGoalSnapshot != null && existingGoalSnapshot.progress.isNotEmpty() -> {
                                if (hasProgressPlanChanged(
                                        existingGoal = existingGoalSnapshot,
                                        newNoOfDays = noOfDays.value.noOfDays,
                                        newOccurrence = frequency.value.frequency,
                                        newStartDate = startDate.value.startDate
                                    )
                                ) {
                                    mergeEditedProgress(
                                        existingProgress = existingGoalSnapshot.progress,
                                        regeneratedProgress = generatedProgress
                                    )
                                } else {
                                    existingGoalSnapshot.progress
                                }
                            }
                            else -> generatedProgress
                        }
                        val goal = Goal(
                            id = currentGoalId,
                            title = goalName.value.goalName,
                            durationInfo = durationInfo.value.durationInfo,
                            occurrence = frequency.value.frequency,
                            alarmTime = alarmTime.value.alarmTime,
                            startDate = startDate.value.startDate,
                            progress = progressList,
                            color = goalColor.value,
                            completed = goalCompleted.value,
                            noOfDays = noOfDays.value.noOfDays,
                            userId = userId.value,
                            focusSet = focusTime.value.focusTime,
                            description = description.value.description,
                        )
                         goalRepository.save(goal){goalId ->
                             val goalWithId = goal.copy(id = goalId)
                             if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                 if (isEditing && existingGoalSnapshot != null) {
                                     goalRepository.cancelRemindersForGoal(
                                         existingGoalSnapshot,
                                         existingGoalSnapshot.progress
                                     )
                                 }
                                 if (goalWithId.alarmTime != null)  {
                                     scheduleReminders(
                                         goalWithId,
                                         dayProgressList = progressList
                                     )
                                 }
                             }
                         }




                        _eventFlow.emit(UiEvent.SaveNote)
                        _eventFlow.emit(UiEvent.ShowSnackbar("Task saved!"))
                    } catch (e: InvalidGoalException) {

                        Log.d("Task", "could not save")
                        _eventFlow.emit(
                            UiEvent.ShowSnackbar(
                                message = e.message ?: "Couldn't save task"
                            )
                        )

                    }
                }
            }

            is AddChallengeEvent.EnteredDescription -> {
                _description.value = _description.value.copy(
                    description = event.value
                )
            }
        }
    }

    fun onColorSelected(color: Int) {
        _goalColor.intValue = color
    }

    fun onNoOfDaysSelected(noOfDays: Int) {
        _noOfDays.value = _noOfDays.value.copy(
            noOfDays = noOfDays
        )
    }

    fun addDay(day: String) {
        if (!selectedDays.value.contains(day)) {
            _selectedDays.value += day

            val occurrence =
                OccurrenceSelection(Occurrence.CUSTOM, convertToDayOfWeekSet(_selectedDays.value))
            _frequency.value = _frequency.value.copy(
                frequency = occurrence
            )
        }
    }

    fun removeDay(day: String) {
        _selectedDays.value = _selectedDays.value - day
        if (_selectedDays.value.isNotEmpty()) {
            val occurrence =
                OccurrenceSelection(Occurrence.CUSTOM, convertToDayOfWeekSet(_selectedDays.value))
            _frequency.value = _frequency.value.copy(
                frequency = occurrence
            )
        } else {
            val occurrence =
                OccurrenceSelection(
                    Occurrence.DAILY,
                    setOf(
                        DayOfWeek.MONDAY,
                        DayOfWeek.TUESDAY,
                        DayOfWeek.WEDNESDAY,
                        DayOfWeek.THURSDAY,
                        DayOfWeek.FRIDAY,
                        DayOfWeek.SATURDAY,
                        DayOfWeek.SUNDAY,
                    )
                )
            _frequency.value = _frequency.value.copy(
                frequency = occurrence
            )
        }
    }

    fun timerIncrement() {
        _focusTime.value = _focusTime.value.copy(
            focusTime = focusTime.value.focusTime + minutesToMilliseconds(10)

        )
    }

    fun timerDecrement() {
        _focusTime.value = _focusTime.value.copy(
            focusTime = focusTime.value.focusTime - minutesToMilliseconds(10)

        )
    }

    fun generateProgress(
        noOfDays: Int,
        selectedDays: List<DayOfWeek>,
        startDateMillis: Long
    ): List<DayProgress> {
        val progressList = mutableListOf<DayProgress>()

        // Generate day slots from the selected start date (normalized to day start)
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = if (startDateMillis > 0L) startDateMillis else System.currentTimeMillis()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        var daysAdded = 0
        while (daysAdded < noOfDays) {
            val dayOfWeek = mapCalendarDayToGoalDay(calendar.get(Calendar.DAY_OF_WEEK))
            if (dayOfWeek in selectedDays) {
                progressList.add(DayProgress(calendar.timeInMillis, false, 0.0))
                daysAdded++
            }
            calendar.add(Calendar.DAY_OF_MONTH, 1) // Add one day
        }

        return progressList
    }

    val alarmPermissionNeeded = goalRepository.alarmPermissionNeeded
    @RequiresApi(Build.VERSION_CODES.M)
    fun scheduleReminders(goal: Goal, dayProgressList: List<DayProgress>) {
        viewModelScope.launch {
            goalRepository.scheduleRemindersForGoal(goal, dayProgressList)
        }
    }

    fun beginEdit(goal: Goal) {
        currentGoalId = goal.id
        _isEditing.value = goal.id != null
        _goalState.value = _goalState.value.copy(goal = goal)
        _goalName.value = _goalName.value.copy(goalName = goal.title)
        _description.value = _description.value.copy(description = goal.description)
        _frequency.value = _frequency.value.copy(frequency = goal.occurrence)
        _selectedDays.value = if (goal.occurrence.selectedDays.isEmpty()) {
            defaultSelectedDays
        } else {
            goal.occurrence.selectedDays.map { getAbbreviation(it) }
        }
        _focusTime.value = _focusTime.value.copy(focusTime = goal.focusSet)
        _alarmTime.value = _alarmTime.value.copy(alarmTime = goal.alarmTime)
        _startDate.value = _startDate.value.copy(startDate = goal.startDate)
        _goalColor.intValue = goal.color
        initialDraftColor = goal.color
        _goalCompleted.value = goal.completed
        _progress.value = goal.progress
        _noOfDays.value = _noOfDays.value.copy(noOfDays = goal.noOfDays)
        _durationInfo.value = _durationInfo.value.copy(durationInfo = goal.durationInfo)
        userId.value = goal.userId
    }

    fun clearAlarmTime() {
        _alarmTime.value = _alarmTime.value.copy(alarmTime = null)
    }

    fun setFocusDurationMinutes(minutes: Int) {
        _focusTime.value = _focusTime.value.copy(
            focusTime = minutesToMilliseconds(minutes.coerceIn(0, 240))
        )
    }

    fun showSnackbar() {
        viewModelScope.launch {
            SnackbarController.sendEvent(
                event = SnackbarEvent(
                    message = "Task added Successfully",

                    )
            )
        }
    }

    fun hasUnsavedDraft(): Boolean {
        val hasTitle = goalName.value.goalName.isNotBlank()
        val hasDescription = description.value.description.isNotBlank()
        val hasReminder = alarmTime.value.alarmTime != null
        val hasCustomFrequency = frequency.value.frequency != defaultFrequency
        val hasCustomFocus = focusTime.value.focusTime != 0L
        val hasCustomDays = noOfDays.value.noOfDays != 30
        val hasCustomColor = goalColor.value != initialDraftColor
        return hasTitle || hasDescription || hasReminder || hasCustomFrequency || hasCustomFocus || hasCustomDays || hasCustomColor
    }

    fun resetDraft() {
        currentGoalId = null
        _isEditing.value = false
        _goalName.value = _goalName.value.copy(goalName = "")
        _description.value = _description.value.copy(description = "")
        _frequency.value = _frequency.value.copy(frequency = defaultFrequency)
        _selectedDays.value = defaultSelectedDays
        _focusTime.value = _focusTime.value.copy(focusTime = 0L)
        _alarmTime.value = _alarmTime.value.copy(alarmTime = null)
        _noOfDays.value = _noOfDays.value.copy(noOfDays = 30)
        _durationInfo.value = _durationInfo.value.copy(durationInfo = GoalScreenState().durationInfo)
        _startDate.value = _startDate.value.copy(startDate = System.currentTimeMillis())
        _goalColor.intValue = Goal.goalColors.random().toArgb()
        initialDraftColor = _goalColor.intValue
        _goalCompleted.value = false
    }

    fun applyStarterTemplate(
        title: String,
        description: String,
        focusMinutes: Int,
        noOfDays: Int
    ) {
        resetDraft()
        _goalName.value = _goalName.value.copy(goalName = title)
        _description.value = _description.value.copy(description = description)
        _focusTime.value = _focusTime.value.copy(focusTime = minutesToMilliseconds(focusMinutes))
        _noOfDays.value = _noOfDays.value.copy(noOfDays = noOfDays)
    }


}

internal fun mapCalendarDayToGoalDay(calendarDay: Int): DayOfWeek {
    return when (calendarDay) {
        Calendar.MONDAY -> DayOfWeek.MONDAY
        Calendar.TUESDAY -> DayOfWeek.TUESDAY
        Calendar.WEDNESDAY -> DayOfWeek.WEDNESDAY
        Calendar.THURSDAY -> DayOfWeek.THURSDAY
        Calendar.FRIDAY -> DayOfWeek.FRIDAY
        Calendar.SATURDAY -> DayOfWeek.SATURDAY
        Calendar.SUNDAY -> DayOfWeek.SUNDAY
        else -> DayOfWeek.MONDAY
    }
}

private fun startOfDayMillis(millis: Long): Long {
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = millis
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    return calendar.timeInMillis
}

internal fun hasProgressPlanChanged(
    existingGoal: Goal,
    newNoOfDays: Int,
    newOccurrence: OccurrenceSelection,
    newStartDate: Long
): Boolean {
    return existingGoal.noOfDays != newNoOfDays ||
        existingGoal.occurrence != newOccurrence ||
        startOfDayMillis(existingGoal.startDate) != startOfDayMillis(newStartDate)
}

internal fun mergeEditedProgress(
    existingProgress: List<DayProgress>,
    regeneratedProgress: List<DayProgress>,
    nowMillis: Long = System.currentTimeMillis()
): List<DayProgress> {
    val todayStart = startOfDayMillis(nowMillis)
    val existingByDay = existingProgress.associateBy { startOfDayMillis(it.date) }

    val preservedHistory = existingProgress.filter { progress ->
        val dayStart = startOfDayMillis(progress.date)
        progress.completed || dayStart < todayStart
    }

    val rebuiltFuture = regeneratedProgress.map { progress ->
        val dayStart = startOfDayMillis(progress.date)
        val existing = existingByDay[dayStart]
        if (existing != null && existing.completed) {
            existing
        } else {
            progress.copy(
                completed = false,
                hoursSpent = existing?.hoursSpent ?: 0.0
            )
        }
    }

    return (preservedHistory + rebuiltFuture)
        .distinctBy { startOfDayMillis(it.date) }
        .sortedBy { it.date }
}











