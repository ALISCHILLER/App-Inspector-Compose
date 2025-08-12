package com.msa.appinspector.domain.usecase

import com.msa.appinspector.domain.model.AppInfo
import com.msa.appinspector.domain.model.Resource
import com.msa.appinspector.domain.repository.AppRepositoryInterface
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class GetInstalledAppsUseCase @Inject constructor(
    private val appRepository: AppRepositoryInterface
) {
    operator fun invoke(): Flow<Resource<List<AppInfo>>> = flow {
        emit(Resource.Loading)
        try {
            val apps = appRepository.getInstalledApps()
            emit(Resource.Success(apps))
        } catch (e: Exception) {
            emit(Resource.Error(e.message))
        }
    }
}