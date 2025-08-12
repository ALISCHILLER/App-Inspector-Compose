package com.msa.appinspector.domain.model

import android.graphics.drawable.Drawable

data class AppInfo(
    val packageName: String,
    val appName: String,
    val icon: Drawable,
    val isDebuggable: Boolean,
    val isSystemApp: Boolean,
    val versionName: String,
    val versionCode: Long
)