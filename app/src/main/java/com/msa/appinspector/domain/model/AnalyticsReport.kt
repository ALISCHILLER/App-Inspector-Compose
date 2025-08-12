package com.msa.appinspector.domain.model

data class AnalyticsReport(
    val totalLogs: Int,
    val errorCount: Int,
    val warningCount: Int,
    val infoCount: Int,
    val debugCount: Int,
    val verboseCount: Int,
    val detectedPatterns: List<String>,
    val patternCounts: Map<String, Int>
)