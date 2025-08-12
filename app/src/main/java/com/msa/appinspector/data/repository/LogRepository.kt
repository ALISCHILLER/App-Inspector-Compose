package com.msa.appinspector.data.repository

import com.msa.appinspector.data.database.AppDatabase
import com.msa.appinspector.data.database.dao.LogDao
import com.msa.appinspector.data.database.entities.LogEntity
import com.msa.appinspector.data.database.entities.toEntity
import com.msa.appinspector.domain.model.LogEntry
import com.msa.appinspector.domain.model.LogFilter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LogRepository @Inject constructor(
    private val logDao: LogDao
) {

    fun getLogsForPackage(
        packageName: String,
        limit: Int = 100,
        filter: LogFilter = LogFilter.ALL
    ): Flow<List<LogEntry>> {
        val logFlow = when (filter) {
            LogFilter.ALL -> logDao.getLogsForPackage(packageName, limit)
            is LogFilter.ByLevel -> logDao.getFilteredLogsForPackage(
                packageName, filter.levels, limit
            )
            is LogFilter.ByPattern -> logDao.getLogsWithPattern(
                packageName, filter.patternIds, limit
            )
        }

        return logFlow.map { logs ->
            logs.map { logEntity ->
                logEntity.toDomainModel()
            }
        }
    }

    suspend fun insertLog(logEntry: LogEntry) = withContext(Dispatchers.IO) {
        logDao.insert(logEntry.toEntity())
    }

    suspend fun clearLogsForPackage(packageName: String) = withContext(Dispatchers.IO) {
        logDao.clearLogsForPackage(packageName)
    }
}