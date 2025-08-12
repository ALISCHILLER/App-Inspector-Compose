package com.msa.appinspector.features.main.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.msa.appinspector.core.logging.LogService
import com.msa.appinspector.domain.model.AppInfo
import com.msa.appinspector.domain.model.Resource
import com.msa.appinspector.domain.usecase.GetInstalledAppsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val getInstalledAppsUseCase: GetInstalledAppsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState

    private val _selectedApp = MutableStateFlow<AppInfo?>(null)
    val selectedApp: StateFlow<AppInfo?> = _selectedApp

    init {
        loadApps()
    }

    fun loadApps() {
        getInstalledAppsUseCase().onEach { result ->
            _uiState.value = when (result) {
                is Resource.Success -> UiState.Success(result.data)
                is Resource.Error -> UiState.Error(result.message ?: "Unknown error")
                Resource.Loading -> UiState.Loading
            }
        }.launchIn(viewModelScope)
    }

    fun selectApp(app: AppInfo) {
        _selectedApp.value = app
        LogService.start(getApplication(), app.packageName)
    }

    fun clearSelectedApp() {
        _selectedApp.value = null
        LogService.stop(getApplication())
    }

    sealed class UiState {
        object Loading : UiState()
        data class Success(val apps: List<AppInfo>) : UiState()
        data class Error(val message: String) : UiState()
    }
}