package com.msa.appinspector.core.logging

import android.content.Context
import androidx.startup.Initializer
import com.msa.appinspector.core.root.RootUtils

class LogServiceInitializer : Initializer<Unit> {
    override fun create(context: Context) {
        // شروع سرویس لاگینگ اگر فعال باشد
        if (context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
                .getBoolean("live_log_enabled", true)) {
            LogService.start(context, "com.example.app")
        }
    }

    override fun dependencies(): List<Class<out Initializer<*>>> {
        return emptyList()
    }
}