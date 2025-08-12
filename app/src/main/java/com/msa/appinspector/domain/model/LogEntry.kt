package com.msa.appinspector.domain.model

import java.util.*

data class LogEntry(
    val id: String = UUID.randomUUID().toString(),
    val timestamp: Long = System.currentTimeMillis(),
    val pid: Int,
    val tid: Int,
    val level: String,
    val tag: String,
    val message: String,
    val packageName: String,
    val detectedPatterns: List<String> = emptyList(),
    val isAnomaly: Boolean = false
)