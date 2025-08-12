package com.msa.appinspector.core

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * مدیریت تنظیمات با استفاده از DataStore
 *
 * این کلاس برای ذخیره و دریافت تنظیمات پروژه از DataStore استفاده می‌کند.
 */
@Singleton
class PreferencesManager @Inject constructor(
    @ApplicationContext context: Context
) {

    private object PreferencesKeys {
        val LIVE_LOG_ENABLED = booleanPreferencesKey("live_log_enabled")
        val LOG_SERVICE_ENABLED = booleanPreferencesKey("log_service_enabled")
        val LOG_ALERTS_ENABLED = booleanPreferencesKey("log_alerts_enabled")
        val ERROR_NOTIFICATIONS_ENABLED = booleanPreferencesKey("error_notifications_enabled")
        val WARNING_NOTIFICATIONS_ENABLED = booleanPreferencesKey("warning_notifications_enabled")
        val INFO_NOTIFICATIONS_ENABLED = booleanPreferencesKey("info_notifications_enabled")
        val ROOT_ACCESS_ENABLED = booleanPreferencesKey("root_access_enabled")
        val MONITORED_PACKAGE = stringPreferencesKey("monitored_package")
    }

    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_settings")

    private val dataStore = context.dataStore

    // Live Log Monitoring
    val liveLogEnabled: Flow<Boolean> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.LIVE_LOG_ENABLED] ?: true
        }

    suspend fun setLiveLogEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.LIVE_LOG_ENABLED] = enabled
        }
    }

    // Log Service
    val logServiceEnabled: Flow<Boolean> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.LOG_SERVICE_ENABLED] ?: true
        }

    suspend fun setLogServiceEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.LOG_SERVICE_ENABLED] = enabled
        }
    }

    // Log Alerts
    val logAlertsEnabled: Flow<Boolean> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.LOG_ALERTS_ENABLED] ?: true
        }

    suspend fun setLogAlertsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.LOG_ALERTS_ENABLED] = enabled
        }
    }

    // Error Notifications
    val errorNotificationsEnabled: Flow<Boolean> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.ERROR_NOTIFICATIONS_ENABLED] ?: true
        }

    suspend fun setErrorNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.ERROR_NOTIFICATIONS_ENABLED] = enabled
        }
    }

    // Warning Notifications
    val warningNotificationsEnabled: Flow<Boolean> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.WARNING_NOTIFICATIONS_ENABLED] ?: true
        }

    suspend fun setWarningNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.WARNING_NOTIFICATIONS_ENABLED] = enabled
        }
    }

    // Info Notifications
    val infoNotificationsEnabled: Flow<Boolean> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.INFO_NOTIFICATIONS_ENABLED] ?: false
        }

    suspend fun setInfoNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.INFO_NOTIFICATIONS_ENABLED] = enabled
        }
    }

    // Root Access
    val rootAccessEnabled: Flow<Boolean> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.ROOT_ACCESS_ENABLED] ?: false
        }

    suspend fun setRootAccessEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.ROOT_ACCESS_ENABLED] = enabled
        }
    }

    // Monitored Package
    val monitoredPackage: Flow<String> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.MONITORED_PACKAGE] ?: ""
        }

    suspend fun setMonitoredPackage(packageName: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.MONITORED_PACKAGE] = packageName
        }
    }
}