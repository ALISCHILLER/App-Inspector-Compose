package com.msa.appinspector.core.logging




import com.msa.appinspector.domain.model.LogEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

/**
 * پردازشگر لاگ‌ها
 *
 * این کلاس مسئول پردازش جریان لاگ‌ها و تشخیص الگوهای آن‌ها است.
 */
class LogProcessor @Inject constructor() {

    /**
     * پردازش یک جریان از خطوط لاگ
     */
    fun processLogLines(
        logLines: Flow<String>,
        packageName: String,
        coroutineContext: CoroutineContext = EmptyCoroutineContext
    ): Flow<LogEntry> = flow {
        logLines.collect { line ->
            val logEntry = PatternDetector.processLogLine(line, packageName)
            emit(logEntry)
        }
    }.flowOn(coroutineContext)

    /**
     * پردازش یک جریان از خطوط لاگ با فیلتر سطح
     */
    fun processLogLinesWithLevelFilter(
        logLines: Flow<String>,
        packageName: String,
        levels: List<String>,
        coroutineContext: CoroutineContext = EmptyCoroutineContext
    ): Flow<LogEntry> = flow {
        logLines.collect { line ->
            val logEntry = PatternDetector.processLogLine(line, packageName)
            if (logEntry.level in levels) {
                emit(logEntry)
            }
        }
    }.flowOn(coroutineContext)

    /**
     * پردازش یک جریان از خطوط لاگ با فیلتر الگو
     */
    fun processLogLinesWithPatternFilter(
        logLines: Flow<String>,
        packageName: String,
        patterns: List<String>,
        coroutineContext: CoroutineContext = EmptyCoroutineContext
    ): Flow<LogEntry> = flow {
        logLines.collect { line ->
            val logEntry = PatternDetector.processLogLine(line, packageName)
            if (logEntry.detectedPatterns.any { it in patterns }) {
                emit(logEntry)
            }
        }
    }.flowOn(coroutineContext)

    /**
     * پردازش یک جریان از خطوط لاگ با فیلتر امنیتی
     */
    fun processLogLinesWithSecurityFilter(
        logLines: Flow<String>,
        packageName: String,
        coroutineContext: CoroutineContext = EmptyCoroutineContext
    ): Flow<LogEntry> = flow {
        logLines.collect { line ->
            val logEntry = PatternDetector.processLogLine(line, packageName)
            if (PatternDetector.hasSecurityPatterns(logEntry.message)) {
                emit(logEntry)
            }
        }
    }.flowOn(coroutineContext)

    /**
     * پردازش یک جریان از خطوط لاگ با فیلتر عملکرد
     */
    fun processLogLinesWithPerformanceFilter(
        logLines: Flow<String>,
        packageName: String,
        coroutineContext: CoroutineContext = EmptyCoroutineContext
    ): Flow<LogEntry> = flow {
        logLines.collect { line ->
            val logEntry = PatternDetector.processLogLine(line, packageName)
            if (PatternDetector.hasPerformancePatterns(logEntry.message)) {
                emit(logEntry)
            }
        }
    }.flowOn(coroutineContext)

    /**
     * پردازش یک جریان از خطوط لاگ با فیلتر شبکه
     */
    fun processLogLinesWithNetworkFilter(
        logLines: Flow<String>,
        packageName: String,
        coroutineContext: CoroutineContext = EmptyCoroutineContext
    ): Flow<LogEntry> = flow {
        logLines.collect { line ->
            val logEntry = PatternDetector.processLogLine(line, packageName)
            if (PatternDetector.hasNetworkPatterns(logEntry.message)) {
                emit(logEntry)
            }
        }
    }.flowOn(coroutineContext)

    /**
     * پردازش یک جریان از خطوط لاگ با فیلتر ناهنجاری
     */
    fun processLogLinesWithAnomalyFilter(
        logLines: Flow<String>,
        packageName: String,
        coroutineContext: CoroutineContext = EmptyCoroutineContext
    ): Flow<LogEntry> = flow {
        logLines.collect { line ->
            val logEntry = PatternDetector.processLogLine(line, packageName)
            if (logEntry.isAnomaly) {
                emit(logEntry)
            }
        }
    }.flowOn(coroutineContext)
}