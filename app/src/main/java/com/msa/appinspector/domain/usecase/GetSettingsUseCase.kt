package com.msa.appinspector.domain.usecase

import com.msa.appinspector.domain.model.Resource
import com.msa.appinspector.domain.model.Settings
import com.msa.appinspector.domain.repository.SettingsRepositoryInterface
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class GetSettingsUseCase @Inject constructor(
    private val settingsRepository: SettingsRepositoryInterface
) {
    operator fun invoke(): Flow<Resource<Settings>> = flow {
        emit(Resource.Loading)
        try {
            val settings = settingsRepository.getSettings()
            emit(Resource.Success(settings))
        } catch (e: Exception) {
            emit(Resource.Error(e.message))
        }
    }
}

class UpdateSettingsUseCase @Inject constructor(
    private val settingsRepository: SettingsRepositoryInterface
) {
    operator fun invoke(settings: Settings): Flow<Resource<Settings>> = flow {
        emit(Resource.Loading)
        try {
            settingsRepository.updateSettings(settings)
            emit(Resource.Success(settings))
        } catch (e: Exception) {
            emit(Resource.Error(e.message))
        }
    }
}