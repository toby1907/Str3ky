package com.toby1907.str3ky.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.toby1907.str3ky.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    fun replayAppTour(onReady: () -> Unit) {
        viewModelScope.launch {
            settingsRepository.resetAppTour()
            onReady()
        }
    }
}
