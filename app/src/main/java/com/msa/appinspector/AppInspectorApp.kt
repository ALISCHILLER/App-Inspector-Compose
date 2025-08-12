package com.msa.appinspector

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.msa.appinspector.core.logging.LogService
import com.msa.appinspector.workers.LogRotationWorker
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class AppInspectorApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override fun onCreate() {
        super.onCreate()

        // شروع سرویس لاگینگ اگر فعال باشد
        if (getSharedPreferences("app_settings", MODE_PRIVATE)
                .getBoolean("live_log_enabled", true)) {
            LogService.start(this)
        }

        // برنامه‌ریزی کار چرخش لاگ‌ها
        LogRotationWorker.schedule(this)
    }

    override fun getWorkManagerConfiguration(): Configuration {
        return Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .setMinimumLoggingLevel(android.util.Log.INFO)
            .build()
    }
}