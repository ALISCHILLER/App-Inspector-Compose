package com.msa.appinspector.core.logging



import com.msa.appinspector.core.Constants
import com.msa.appinspector.domain.model.LogEntry

/**
 * تشخیص الگوهای خاص در پیام‌های لاگ
 *
 * این کلاس روش‌هایی برای تشخیص الگوهای خاص در پیام‌های لاگ فراهم می‌کند.
 */
object PatternDetector {
    /**
     * تشخیص الگوهای امنیتی در پیام
     */
    fun detectSecurityPatterns(message: String): List<String> {
        return Constants.SECURITY_PATTERNS.filter { pattern: String ->
            message.contains(pattern, ignoreCase = true)
        }
    }

    /**
     * تشخیص الگوهای عملکرد در پیام
     */
    fun detectPerformancePatterns(message: String): List<String> {
        return Constants.PERFORMANCE_PATTERNS.filter { pattern: String ->
            message.contains(pattern, ignoreCase = true)
        }
    }

    /**
     * تشخیص الگوهای شبکه در پیام
     */
    fun detectNetworkPatterns(message: String): List<String> {
        return Constants.NETWORK_PATTERNS.filter { pattern: String ->
            message.contains(pattern, ignoreCase = true)
        }
    }


    /**
     * تشخیص همه الگوهای ممکن در پیام
     */
    fun detectAllPatterns(message: String): List<String> {
        val patterns = mutableListOf<String>()

        patterns.addAll(detectSecurityPatterns(message).map { "SECURITY_$it" })
        patterns.addAll(detectPerformancePatterns(message).map { "PERFORMANCE_$it" })
        patterns.addAll(detectNetworkPatterns(message).map { "NETWORK_$it" })

        return patterns
    }

    /**
     * بررسی می‌کند که آیا پیام حاوی الگوی امنیتی است یا خیر
     */
    fun hasSecurityPatterns(message: String): Boolean {
        return detectSecurityPatterns(message).isNotEmpty()
    }

    /**
     * بررسی می‌کند که آیا پیام حاوی الگوی عملکردی است یا خیر
     */
    fun hasPerformancePatterns(message: String): Boolean {
        return detectPerformancePatterns(message).isNotEmpty()
    }

    /**
     * بررسی می‌کند که آیا پیام حاوی الگوی شبکه‌ای است یا خیر
     */
    fun hasNetworkPatterns(message: String): Boolean {
        return detectNetworkPatterns(message).isNotEmpty()
    }

    /**
     * بررسی می‌کند که آیا پیام حاوی الگوی خطرناک است یا خیر
     */
    fun isAnomaly(message: String, level: String): Boolean {
        return level in listOf("ERROR", "WARN", "FATAL") &&
                (hasSecurityPatterns(message) ||
                        hasPerformancePatterns(message) ||
                        hasNetworkPatterns(message))
    }

    /**
     * پردازش یک خط لاگ و تشخیص الگوهای آن
     */
    fun processLogLine(line: String, packageName: String): LogEntry {
        return try {
            // الگوی استاندارد لاگ اندروید: MM-DD HH:MM:SS.MMM PID TID LEVEL/TAG: Message
            val pattern = Regex("""^(\d{2}-\d{2})\s+(\d{2}:\d{2}:\d{2}\.\d{3})\s+(\d+)\s+(\d+)\s+([VDIWEF])\/([^\s:]+)(?::\s+(.*))?$""")
            val match = pattern.matchEntire(line) ?: return createFallbackLog(line, packageName)

            val date = match.groupValues[1]
            val time = match.groupValues[2]
            val pid = match.groupValues[3].toIntOrNull() ?: 0
            val tid = match.groupValues[4].toIntOrNull() ?: 0
            val levelChar = match.groupValues[5]
            val tag = match.groupValues[6]
            val message = match.groupValues.getOrNull(7)?.trim() ?: ""

            // تبدیل سطح به نام کامل
            val level = when (levelChar) {
                "V" -> "VERBOSE"
                "D" -> "DEBUG"
                "I" -> "INFO"
                "W" -> "WARN"
                "E" -> "ERROR"
                "F" -> "FATAL"
                else -> "UNKNOWN"
            }

            // تشخیص الگوهای موجود
            val detectedPatterns = detectAllPatterns(message)
            val isAnomaly = isAnomaly(message, level)

            LogEntry(
                timestamp = parseTimestamp("$date $time"),
                pid = pid,
                tid = tid,
                level = level,
                tag = tag,
                message = message,
                packageName = packageName,
                detectedPatterns = detectedPatterns,
                isAnomaly = isAnomaly
            )
        } catch (e: Exception) {
            createFallbackLog(line, packageName)
        }
    }

    /**
     * تبدیل تاریخ به timestamp
     */
    private fun parseTimestamp(timestamp: String): Long {
        return try {
            val sdf = java.text.SimpleDateFormat("MM-dd HH:mm:ss.SSS", java.util.Locale.getDefault())
            sdf.parse(timestamp)?.time ?: System.currentTimeMillis()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }
    }

    /**
     * ایجاد لاگ پیش‌فرض در صورت خطا در پردازش
     */
    private fun createFallbackLog(line: String, packageName: String): LogEntry {
        return LogEntry(
            timestamp = System.currentTimeMillis(),
            pid = 0,
            tid = 0,
            level = "PARSER_ERROR",
            tag = "LogProcessor",
            message = "Failed to parse log line: $line",
            packageName = packageName
        )
    }
}