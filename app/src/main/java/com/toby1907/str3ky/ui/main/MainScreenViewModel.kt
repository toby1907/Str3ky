package com.toby1907.str3ky.ui.main

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.toby1907.str3ky.data.Goal
import com.toby1907.str3ky.data.User
import com.toby1907.str3ky.repository.GoalRepositoryImpl
import com.toby1907.str3ky.repository.SettingsRepository
import com.toby1907.str3ky.repository.UserRepositoryImpl
import com.toby1907.str3ky.ui.snackbar.SnackbarAction
import com.toby1907.str3ky.ui.snackbar.SnackbarController
import com.toby1907.str3ky.ui.snackbar.SnackbarEvent
import com.toby1907.str3ky.use_case.GoalUseCases
import com.toby1907.str3ky.use_case.GoalsEvent
import com.toby1907.str3ky.use_case.GoalsState
import com.toby1907.str3ky.use_case.util.GoalOrder
import com.toby1907.str3ky.use_case.util.OrderType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainScreenViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val goalRepository: GoalRepositoryImpl,
    private val userRepositoryImpl: UserRepositoryImpl,
    private val dataStore: SettingsRepository,
    private val goalUseCases: GoalUseCases
) : ViewModel() {


    private val existingUserFlow = MutableStateFlow(emptyList<User>())
    private val goalListFlow = MutableStateFlow(emptyList<Goal>())
    val goalList: StateFlow<List<Goal>> = goalListFlow

    val currentUser: StateFlow<User?> = userRepositoryImpl.getUser()
        .map { it.firstOrNull() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    val onboardingCompleted: StateFlow<Boolean?> = dataStore.onboardingCompletedFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    val homeTourCompleted: StateFlow<Boolean?> = dataStore.homeTourCompletedFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    private val _state = mutableStateOf(GoalsState())
    val state: State<GoalsState> = _state

    private var recentlyDeletedNote: Goal? = null

    private var getGoalsJob: Job? = null


    init {
        viewModelScope.launch {
            if (dataStore.checkFirstEntryStatus() != true) {
                dataStore.updateEntryStatus()
            }
        }
        checkAndCreateUserGetList(GoalOrder.Date(OrderType.Descending))
    }

    fun completeOnboarding(skipHomeTour: Boolean = false) {
        viewModelScope.launch {
            dataStore.setOnboardingCompleted(true)
            if (skipHomeTour) {
                dataStore.setHomeTourCompleted(true)
            }
        }
    }

    fun completeHomeTour() {
        viewModelScope.launch {
            dataStore.setHomeTourCompleted(true)
        }
    }

    private fun checkAndCreateUserGetList(goalOrder: GoalOrder) {
        getGoalsJob?.cancel()
        getGoalsJob = viewModelScope.launch {
            val user = userRepositoryImpl.ensureDefaultUser()
            existingUserFlow.value = listOf(user)
            val userId = user.id ?: run {
                _state.value = state.value.copy(isLoading = false)
                return@launch
            }
            goalUseCases.getGoals(goalOrder, userId).collectLatest { goals ->
                _state.value = state.value.copy(
                    goals = goals,
                    goalOrder = goalOrder,
                    isLoading = false
                )
            }
        }
    }


    fun onEvent(event: GoalsEvent) {
        when (event) {
            is GoalsEvent.Order -> {
                if (state.value.goalOrder::class == event.goalOrder::class &&
                    state.value.goalOrder.orderType == event.goalOrder.orderType
                ) {
                    return
                }
                checkAndCreateUserGetList(event.goalOrder)
            }
            is GoalsEvent.DeleteGoal -> {
                viewModelScope.launch {
                    goalUseCases.deleteGoal(event.goal)
                    recentlyDeletedNote = event.goal
                }
            }
            is GoalsEvent.RestoreNote -> {
                viewModelScope.launch {
                    goalUseCases.addGoal(recentlyDeletedNote ?: return@launch)
                    recentlyDeletedNote = null
                }
            }
            is GoalsEvent.ToggleOrderSection -> {
                _state.value = state.value.copy(
                    isOrderSectionVisible = !state.value.isOrderSectionVisible
                )
            }

        }
    }

    private fun deleteUser(vararg users: User)  {
      viewModelScope.launch  { userRepositoryImpl.deleteUsers(*users) }
    }

  /*  private fun getGoals(goalOrder: GoalOrder) {
        getGoalsJob?.cancel()
        getGoalsJob = goalUseCases.getGoals(goalOrder)
            .onEach { goals ->
                _state.value = state.value.copy(
                    goals = goals,
                    goalOrder = goalOrder
                )
            }
            .launchIn(viewModelScope)
    }*/
  fun showDeleteSnackbar() {
      viewModelScope.launch {
          SnackbarController.sendEvent(
              event = SnackbarEvent(
                  message = "Challenge deleted",
                    action = SnackbarAction(
                        name = "Undo",
                        action = {
                            onEvent(GoalsEvent.RestoreNote)
                            SnackbarController.sendEvent(
                                event = SnackbarEvent(
                                    message = "Challenge restored"
                                )
                            )
                        }
                    )

              )
          )
      }
  }

}














