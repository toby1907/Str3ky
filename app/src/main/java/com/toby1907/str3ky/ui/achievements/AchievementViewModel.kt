@file:Suppress("unused")

package com.toby1907.str3ky.ui.achievements

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.toby1907.str3ky.data.Achievement
import com.toby1907.str3ky.data.CountdownTimerManager
import com.toby1907.str3ky.data.User
import com.toby1907.str3ky.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class AchievementViewModel @Inject constructor(
    private val countdownTimerManager: CountdownTimerManager
    , private val userRepository: UserRepository
) : ViewModel() {
    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    private val _achievements = MutableStateFlow<List<Achievement>>(emptyList())
    val achievements: StateFlow<List<Achievement>> = _achievements.asStateFlow()

    private val _recentUnlocked = MutableStateFlow<List<Achievement>>(emptyList())
    val recentUnlocked: StateFlow<List<Achievement>> = _recentUnlocked.asStateFlow()

    // Unseen / unread count for badge
    private val _unseenCount = MutableStateFlow(0)
    val unseenCount: StateFlow<Int> = _unseenCount.asStateFlow()

    init {
        viewModelScope.launch {
            countdownTimerManager.unlockedAchievementsEvent.collect { list ->
                if (list.isEmpty()) return@collect
                _recentUnlocked.value = (_recentUnlocked.value + list)
                    .distinctBy { achievementIdentity(it) }
            }
        }

        // Observe user from repository and update achievements list
        viewModelScope.launch {
            userRepository.getUser().collect { users ->
                val u = users.firstOrNull()
                _user.value = u
                if (u != null) {
                    val updated = getUpdatedAchievements(u)
                    _achievements.value = updated
                    _unseenCount.value = updated.count { it.isUnlocked && !it.isSeen }
                    _recentUnlocked.value = updated.filter { it.isUnlocked && !it.isSeen }
                } else {
                    _achievements.value = emptyList()
                    _unseenCount.value = 0
                    _recentUnlocked.value = emptyList()
                }
            }
        }
    }

    fun clear() {
        _recentUnlocked.value = emptyList()
    }

    // Mark all unlocked achievements as seen (clear unseen counter)
    fun markAllSeen() {
        _unseenCount.value = 0
        _recentUnlocked.value = emptyList()

        // Persist seen flag for all unlocked achievements in the user atomically
        viewModelScope.launch {
            try {
                userRepository.updateUserAtomically { current ->
                    val updated = current.copy(
                        achievementsUnlocked = current.achievementsUnlocked.map { it.copy(isSeen = true) }
                    )
                    updated
                }
            } catch (e: Exception) {
                Log.e("AchievementVM", "markAllSeen failed: ${e.message}", e)
            }
        }
    }

    // Mark a single achievement as seen by name (persisted)
    fun markAchievementSeen(name: String) {
        viewModelScope.launch {
            try {
                userRepository.updateUserAtomically { current ->
                    val updatedList = current.achievementsUnlocked.map {
                        if (it.name == name || achievementIdentity(it) == name) it.copy(isSeen = true) else it
                    }
                    current.copy(achievementsUnlocked = updatedList)
                }
            } catch (e: Exception) {
                Log.e("AchievementVM", "markAchievementSeen failed for '$name': ${e.message}", e)
            }
        }
    }
}















