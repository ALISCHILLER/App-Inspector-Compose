package com.msa.appinspector.features.main.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.msa.appinspector.domain.model.AnalyticsReport
import com.msa.appinspector.domain.model.Resource
import com.msa.appinspector.domain.usecase.AnalyzeLogsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val analyzeLogsUseCase: AnalyzeLogsUseCase
) : ViewModel() {

    private val _analyticsState = MutableStateFlow<AnalyticsState>(AnalyticsState.Loading)
    val analyticsState: StateFlow<AnalyticsState> = _analyticsState

    fun loadAnalyticsReport(packageName: String) {
        analyzeLogsUseCase(packageName).onEach { result ->
            _analyticsState.value = when (result) {
                is Resource.Success -> AnalyticsState.Success(result.data)
                is Resource.Error -> AnalyticsState.Error(result.message ?: "Analysis failed")
                Resource.Loading -> AnalyticsState.Loading
            }
        }.launchIn(viewModelScope)
    }

    sealed class AnalyticsState {
        object Loading : AnalyticsState()
        data class Success(val report: AnalyticsReport) : AnalyticsState()
        data class Error(val message: String) : AnalyticsState()
    }
}