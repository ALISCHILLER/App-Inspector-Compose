package com.msa.appinspector.core.logging




import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleService
import com.msa.appinspector.R
import com.msa.appinspector.core.Constants
import com.msa.appinspector.core.LogRepository
import com.msa.appinspector.core.root.RootUtils
import com.msa.appinspector.domain.model.LogEntry
import com.msa.appinspector.domain.model.Resource
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import javax.inject.Inject

@AndroidEntryPoint
class LogService : LifecycleService(), CoroutineScope {

    @Inject
    lateinit var logRepository: LogRepository

    @Inject
    lateinit var logReaderFactory: LogReaderFactory

    private val job = SupervisorJob()
    override val coroutineContext
        get() = Dispatchers.IO + job

    private var logJob: Job? = null
    private val isRunning = false
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onCreate() {
        super.onCreate()
        acquireWakeLock()
        createNotificationChannel()
    }

    private fun acquireWakeLock() {
        val powerManager = getSystemService(POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "AppInspector::LogServiceWakelock"
        ).apply {
            acquire(10 * 60 * 1000L /*10 minutes*/)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                Constants.NOTIFICATION_CHANNEL_LOG_SERVICE,
                getString(R.string.log_service_channel),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.log_service_channel_desc)
            }

            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> if (!isRunning) startMonitoring(intent)
            ACTION_STOP -> if (isRunning) stopMonitoring()
        }
        return START_STICKY
    }

    private fun startMonitoring(intent: Intent) {
        val packageName = intent.getStringExtra("package_name") ?: return

        val notification = NotificationCompat.Builder(this, Constants.NOTIFICATION_CHANNEL_LOG_SERVICE)
            .setContentTitle(getString(R.string.log_service_running))
            .setContentText(getString(R.string.monitoring_logs))
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .build()

        startForeground(1, notification)

        logJob = launch {
            val logReader = logReaderFactory.create(this@LogService)
            logReader.observeLogs(packageName).collect { logLine ->
                val processedLog = PatternDetector.processLogLine(logLine, packageName)
                logRepository.insertLog(processedLog)
            }
        }
    }

    private fun stopMonitoring() {
        logJob?.cancel()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        super.onDestroy()
        wakeLock?.release()
        logJob?.cancel()
    }

    companion object {
        const val ACTION_START = "com.msa.appinspector.START_LOG_SERVICE"
        const val ACTION_STOP = "com.msa.appinspector.STOP_LOG_SERVICE"

        fun start(context: Context, packageName: String) {
            val intent = Intent(context, LogService::class.java).apply {
                action = ACTION_START
                putExtra("package_name", packageName)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, LogService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}