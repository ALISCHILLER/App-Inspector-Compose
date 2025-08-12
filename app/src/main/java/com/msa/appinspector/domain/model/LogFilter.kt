package com.msa.appinspector.domain.model

sealed class LogFilter {
    object ALL : LogFilter()
    data class ByLevel(val levels: List<String>) : LogFilter()
    data class ByPattern(val patternIds: List<String>) : LogFilter()
}