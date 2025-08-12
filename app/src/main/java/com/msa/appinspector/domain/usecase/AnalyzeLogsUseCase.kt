package com.msa.appinspector.domain.usecase

import com.msa.appinspector.domain.model.AnalyticsReport
import com.msa.appinspector.domain.model.Resource
import com.msa.appinspector.domain.repository.LogRepositoryInterface
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class AnalyzeLogsUseCase @Inject constructor(
    private val logRepository: LogRepositoryInterface
) {
    operator fun invoke(packageName: String): Flow<Resource<AnalyticsReport>> = flow {
        emit(Resource.Loading)
        try {
            val logs = logRepository.getLogsForPackage(packageName)

            val errorCount = logs.count { it.level in listOf("ERROR", "E") }
            val warningCount = logs.count { it.level in listOf("WARN", "W") }
            val infoCount = logs.count { it.level in listOf("INFO", "I") }
            val debugCount = logs.count { it.level in listOf("DEBUG", "D") }
            val verboseCount = logs.count { it.level in listOf("VERBOSE", "V") }

            val allPatterns = logs.flatMap { it.detectedPatterns }.distinct()
            val patternCounts = allPatterns.associateWith { pattern ->
                logs.count { it.detectedPatterns.contains(pattern) }
            }

            val report = AnalyticsReport(
                totalLogs = logs.size,
                errorCount = errorCount,
                warningCount = warningCount,
                infoCount = infoCount,
                debugCount = debugCount,
                verboseCount = verboseCount,
                detectedPatterns = allPatterns,
                patternCounts = patternCounts
            )

            emit(Resource.Success(report))
        } catch (e: Exception) {
            emit(Resource.Error(e.message))
        }
    }
}