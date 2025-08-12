package com.msa.appinspector.features.export

import android.content.Context
import com.msa.appinspector.data.database.entities.LogEntity
import com.msa.appinspector.domain.model.ExportResult
import com.msa.appinspector.domain.model.ExportStatus
import com.msa.appinspector.domain.model.LogEntry
import com.msa.appinspector.features.export.ExportFormat
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

object LogExportManager {
    fun exportLogs(
        logs: List<LogEntity>,
        format: ExportFormat,
        includeSensitive: Boolean,
        context: Context
    ): ExportResult {
        return try {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "app_logs_${timestamp}.${format.name.lowercase()}"
            val directory = context.getExternalFilesDir(null)

            if (directory == null) {
                return ExportResult(ExportStatus.FAILED, "Directory not available")
            }

            val file = File(directory, fileName)
            val writer = FileWriter(file)

            when (format) {
                ExportFormat.JSON -> exportAsJson(logs, writer, includeSensitive)
                ExportFormat.CSV -> exportAsCsv(logs, writer, includeSensitive)
                ExportFormat.TEXT -> exportAsText(logs, writer, includeSensitive)
            }

            writer.close()

            ExportResult(
                status = ExportStatus.SUCCESS,
                filePath = file.absolutePath,
                message = "Exported ${logs.size} logs to ${file.name}"
            )
        } catch (e: Exception) {
            ExportResult(ExportStatus.FAILED, "Export failed: ${e.message}")
        }
    }

    private fun exportAsJson(
        logs: List<LogEntity>,
        writer: FileWriter,
        includeSensitive: Boolean
    ) {
        val jsonArray = JSONArray()

        for (log in logs) {
            val jsonObject = JSONObject().apply {
                put("timestamp", log.timestamp)
                put("pid", log.pid)
                put("tid", log.tid)
                put("level", log.level)
                put("tag", log.tag)
                put("message", if (includeSensitive) log.message else maskSensitiveData(log.message))
                put("packageName", log.packageName)
                put("detectedPatterns", log.detectedPatterns.joinToString(","))
                put("isAnomaly", log.isAnomaly)
            }
            jsonArray.put(jsonObject)
        }

        writer.write(jsonArray.toString(2))
    }

    private fun exportAsCsv(
        logs: List<LogEntity>,
        writer: FileWriter,
        includeSensitive: Boolean
    ) {
        writer.appendLine("Timestamp,PID,TID,Level,Tag,Message,Package,Patterns,Anomaly")

        for (log in logs) {
            val message = if (includeSensitive) log.message else maskSensitiveData(log.message)
            writer.appendLine(
                "${log.timestamp},${log.pid},${log.tid},${log.level},${log.tag}," +
                        "\"$message\",${log.packageName},${log.detectedPatterns.joinToString(" ")},${log.isAnomaly}"
            )
        }
    }

    private fun exportAsText(
        logs: List<LogEntity>,
        writer: FileWriter,
        includeSensitive: Boolean
    ) {
        for (log in logs) {
            val message = if (includeSensitive) log.message else maskSensitiveData(log.message)
            val formattedLog = "[${formatTimestamp(log.timestamp)}] ${log.level}/${log.tag}: $message"
            writer.appendLine(formattedLog)
        }
    }

    private fun maskSensitiveData(message: String): String {
        return message
            .replace(Regex("password=\\w+"), "password=*****")
            .replace(Regex("token=\\w+"), "token=*****")
            .replace(Regex("api_key=\\w+"), "api_key=*****")
            .replace(Regex("secret=\\w+"), "secret=*****")
    }

    private fun formatTimestamp(timestamp: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}