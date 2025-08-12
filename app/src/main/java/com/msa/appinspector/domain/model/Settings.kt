package com.msa.appinspector.domain.model

data class Settings(
    val liveLogEnabled: Boolean = true,
    val logServiceEnabled: Boolean = true,
    val logAlertsEnabled: Boolean = true,
    val errorNotificationsEnabled: Boolean = true,
    val warningNotificationsEnabled: Boolean = true,
    val infoNotificationsEnabled: Boolean = false,
    val rootAccessEnabled: Boolean = false,
    val monitoredPackage: String = ""
)