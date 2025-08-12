package com.msa.appinspector.domain.model

enum class ExportStatus {
    SUCCESS,
    FAILED
}

data class ExportResult(
    val status: ExportStatus,
    val filePath: String? = null,
    val message: String? = null
)