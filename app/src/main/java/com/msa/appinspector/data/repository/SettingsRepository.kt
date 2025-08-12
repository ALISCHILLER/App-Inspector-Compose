package com.msa.appinspector.data.repository

import android.content.Context
import com.msa.appinspector.domain.model.Settings
import com.msa.appinspector.domain.repository.SettingsRepositoryInterface
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : SettingsRepositoryInterface {

    private val sharedPreferences = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)

    override fun getSettings(): Settings {
        return Settings(
            liveLogEnabled = sharedPreferences.getBoolean("live_log_enabled", true),
            logServiceEnabled = sharedPreferences.getBoolean("log_service_enabled", true),
            logAlertsEnabled = sharedPreferences.getBoolean("log_alerts_enabled", true),
            errorNotificationsEnabled = sharedPreferences.getBoolean("error_notifications_enabled", true),
            warningNotificationsEnabled = sharedPreferences.getBoolean("warning_notifications_enabled", true),
            infoNotificationsEnabled = sharedPreferences.getBoolean("info_notifications_enabled", false),
            rootAccessEnabled = sharedPreferences.getBoolean("root_access_enabled", false),
            monitoredPackage = sharedPreferences.getString("monitored_package", "") ?: ""
        )
    }

    override fun updateSettings(settings: Settings) {
        sharedPreferences.edit().apply {
            putBoolean("live_log_enabled", settings.liveLogEnabled)
            putBoolean("log_service_enabled", settings.logServiceEnabled)
            putBoolean("log_alerts_enabled", settings.logAlertsEnabled)
            putBoolean("error_notifications_enabled", settings.errorNotificationsEnabled)
            putBoolean("warning_notifications_enabled", settings.warningNotificationsEnabled)
            putBoolean("info_notifications_enabled", settings.infoNotificationsEnabled)
            putBoolean("root_access_enabled", settings.rootAccessEnabled)
            putString("monitored_package", settings.monitoredPackage)
            apply()
        }
    }
}