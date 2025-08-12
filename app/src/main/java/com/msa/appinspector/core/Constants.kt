package com.msa.appinspector.core

/**
 * ثوابت عمومی پروژه
 *
 * این کلاس شامل ثوابتی است که در سراسر پروژه استفاده می‌شوند.
 */
object Constants {
    // کلیدهای پreference
    const val PREF_KEY_LIVE_LOG_ENABLED = "pref_key_live_log_enabled"
    const val PREF_KEY_LOG_SERVICE_ENABLED = "pref_key_log_service_enabled"
    const val PREF_KEY_LOG_ALERTS_ENABLED = "pref_key_log_alerts_enabled"
    const val PREF_KEY_ERROR_NOTIFICATIONS_ENABLED = "pref_key_error_notifications_enabled"
    const val PREF_KEY_WARNING_NOTIFICATIONS_ENABLED = "pref_key_warning_notifications_enabled"
    const val PREF_KEY_INFO_NOTIFICATIONS_ENABLED = "pref_key_info_notifications_enabled"
    const val PREF_KEY_ROOT_ACCESS_ENABLED = "pref_key_root_access_enabled"
    const val PREF_KEY_MONITORED_PACKAGE = "pref_key_monitored_package"

    // کدهای نتیجه
    const val REQUEST_CODE_PERMISSIONS = 1001
    const val REQUEST_CODE_ROOT_ACCESS = 1002
    const val REQUEST_CODE_SETTINGS = 1003

    // نام‌های کانال‌های نوتیفیکیشن
    const val NOTIFICATION_CHANNEL_LOG_SERVICE = "log_service"
    const val NOTIFICATION_CHANNEL_LOG_ALERTS = "log_alerts"

    // مدت زمان نگهداری لاگ‌ها
    const val LOG_RETENTION_DAYS = 30

    // حداکثر تعداد لاگ‌ها
    const val MAX_LOG_COUNT = 100000

    // مدت زمان تأخیر برای اجرای عملیات‌های پس‌زمینه
    const val BACKGROUND_TASK_DELAY = 5000L // 5 ثانیه

    // الگوهای تشخیص
    val SECURITY_PATTERNS = listOf(
        "password",
        "token",
        "api_key",
        "secret",
        "encryption",
        "decrypt",
        "encrypt",
        "keystore",
        "credential",
        "login"
    )

    val PERFORMANCE_PATTERNS = listOf(
        "slow",
        "performance",
        "lag",
        "jank",
        "fps",
        "render",
        "draw",
        "measure",
        "layout",
        "inflate"
    )

    val NETWORK_PATTERNS = listOf(
        "http",
        "https",
        "network",
        "socket",
        "timeout",
        "connection",
        "request",
        "response",
        "dns",
        "latency"
    )

    // سطوح لاگ
    val LOG_LEVELS = listOf("VERBOSE", "DEBUG", "INFO", "WARN", "ERROR", "FATAL")

    // رنگ‌های سطح لاگ
    val LOG_LEVEL_COLORS = mapOf(
        "VERBOSE" to "#9E9E9E",
        "DEBUG" to "#4CAF50",
        "INFO" to "#2196F3",
        "WARN" to "#FFA726",
        "ERROR" to "#F44336",
        "FATAL" to "#D50000"
    )
}