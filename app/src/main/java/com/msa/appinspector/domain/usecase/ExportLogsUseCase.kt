package com.msa.appinspector.domain.usecase

import android.content.Context
import com.msa.appinspector.domain.model.ExportFormat
import com.msa.appinspector.domain.model.ExportResult
import com.msa.appinspector.domain.model.Resource
import com.msa.appinspector.domain.repository.LogRepositoryInterface
import com.msa.appinspector.features.export.ExportFormat as AppExportFormat
import com.msa.appinspector.features.export.LogExportManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class ExportLogsUseCase @Inject constructor(
    private val logRepository: LogRepositoryInterface,
    private val context: Context
) {
    operator fun invoke(
        packageName: String,
        format: ExportFormat,
        includeSensitive: Boolean
    ): Flow<Resource<ExportResult>> = flow {
        emit(Resource.Loading)
        try {
            val logs = logRepository.getLogsForPackage(packageName)
            val appFormat = when (format) {
                ExportFormat.JSON -> AppExportFormat.JSON
                ExportFormat.CSV -> AppExportFormat.CSV
                ExportFormat.TEXT -> AppExportFormat.TEXT
            }

            val result = LogExportManager.exportLogs(
                logs.map { it.toEntity() },
                appFormat,
                includeSensitive,
                context
            )

            emit(Resource.Success(result))
        } catch (e: Exception) {
            emit(Resource.Error(e.message))
        }
    }
}