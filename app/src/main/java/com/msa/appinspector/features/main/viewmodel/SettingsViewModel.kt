package com.msa.appinspector.features.main.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.msa.appinspector.domain.model.SettingsState
import com.msa.appinspector.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val getSettingsUseCase: GetSettingsUseCase,
    private val updateSettingsUseCase: UpdateSettingsUseCase
) : ViewModel() {

    private val _settingsState = MutableStateFlow<SettingsState>(SettingsState.Loading)
    val settingsState: StateFlow<SettingsState> = _settingsState

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            getSettingsUseCase().collect { result ->
                _settingsState.value = when (result) {
                    is Resource.Success -> SettingsState.Success(result.data)
                    is Resource.Error -> SettingsState.Error(result.message ?: "Unknown error")
                    Resource.Loading -> SettingsState.Loading
                }
            }
        }
    }

    fun toggleLiveLog(enabled: Boolean) {
        updateSetting { copy(liveLogEnabled = enabled) }
    }

    fun toggleLogService(enabled: Boolean) {
        updateSetting { copy(logServiceEnabled = enabled) }
    }

    fun toggleLogAlerts(enabled: Boolean) {
        updateSetting { copy(logAlertsEnabled = enabled) }
    }

    fun toggleErrorNotifications(enabled: Boolean) {
        updateSetting { copy(errorNotificationsEnabled = enabled) }
    }

    fun toggleWarningNotifications(enabled: Boolean) {
        updateSetting { copy(warningNotificationsEnabled = enabled) }
    }

    fun toggleInfoNotifications(enabled: Boolean) {
        updateSetting { copy(infoNotificationsEnabled = enabled) }
    }

    fun toggleRootAccess(enabled: Boolean) {
        updateSetting { copy(rootAccessEnabled = enabled) }
    }

    private fun updateSetting(update: Settings.() -> Settings) {
        val currentState = (_settingsState.value as? SettingsState.Success)?.settings
        if (currentState != null) {
            val updatedSettings = currentState.update()
            viewModelScope.launch {
                updateSettingsUseCase(updatedSettings).collect { result ->
                    if (result is Resource.Success) {
                        _settingsState.value = SettingsState.Success(result.data)
                    }
                }
            }
        }
    }

    sealed class SettingsState {
        object Loading : SettingsState()
        data class Success(val settings: Settings) : SettingsState()
        data class Error(val message: String) : SettingsState()
    }
}