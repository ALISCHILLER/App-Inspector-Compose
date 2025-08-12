package com.msa.appinspector.core.logging



import android.content.Context
import android.util.Log
import com.msa.appinspector.core.root.RootUtils
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.internal.closeQuietly
import java.io.BufferedReader
import java.io.InputStreamReader
import javax.inject.Inject

/**
 * خواننده لاگ‌ها از منابع مختلف
 *
 * این کلاس مسئول خواندن لاگ‌ها از منابع مختلف مانند logcat، دسترسی روت و غیره است.
 */
class LogReader @AssistedInject constructor(
    @Assisted private val context: Context
) {
    private val TAG = "LogReader"
    private val bufferSize = 8192
    private val logBuffer = CharArray(bufferSize)

    sealed class LogSource {
        object AdbBridge : LogSource()
        object DebuggableApp : LogSource()
        object RootAccess : LogSource()
        object None : LogSource()
    }

    fun getSourceForPackage(packageName: String): LogSource {
        return when {
            RootUtils.isRootAccessSafe() -> LogSource.RootAccess
            isDebuggableApp(packageName) -> LogSource.DebuggableApp
            isAdbConnected() -> LogSource.AdbBridge
            else -> LogSource.None
        }
    }

    fun observeLogs(packageName: String): Flow<String> = callbackFlow {
        val source = getSourceForPackage(packageName)
        if (source == LogSource.None) {
            close(IllegalStateException("No valid log source available"))
            return@callbackFlow
        }

        val command = buildLogcatCommand(packageName, source)
        val process = try {
            Runtime.getRuntime().exec(command)
        } catch (e: Exception) {
            close(e)
            return@callbackFlow
        }

        val reader = BufferedReader(InputStreamReader(process.inputStream), bufferSize)
        val job = launch (Dispatchers.IO) {
            try {
                while (true) {
                    val bytesRead = reader.read(logBuffer)
                    if (bytesRead == -1) break
                    val logChunk = String(logBuffer, 0, bytesRead)
                    logChunk.lineSequence().forEach { line ->
                        if (line.contains(packageName) && !isClosedForSend && !trySend(line).isSuccess) {
                            throw CancellationException("Log collection cancelled")
                        }
                    }
                }
            } finally {
                reader.closeQuietly()
                process.destroy()
            }
        }

        awaitClose {
            job.cancel()
            reader.closeQuietly()
            process.destroy()
        }
    }.flowOn(Dispatchers.IO)
        .buffer(Channel.UNLIMITED)

    private fun buildLogcatCommand(packageName: String, source: LogSource): Array<String> {
        return when (source) {
            LogSource.RootAccess -> arrayOf("su", "-c", "logcat -v threadtime")
            LogSource.DebuggableApp -> {
                val pid = getPidForPackage(packageName)
                if (pid != null) {
                    arrayOf("logcat", "-v", "threadtime", "--pid=$pid")
                } else {
                    arrayOf("sh", "-c", "logcat -v threadtime | grep $packageName")
                }
            }
            LogSource.AdbBridge -> arrayOf("sh", "-c", "logcat -v threadtime | grep $packageName")
            LogSource.None -> throw IllegalStateException("No valid log source")
        }
    }

    private fun getPidForPackage(packageName: String): Int? = try {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
        am.runningAppProcesses?.firstOrNull { it.processName == packageName }?.pid
    } catch (e: Exception) {
        Log.e(TAG, "Failed to get PID for $packageName", e)
        null
    }

    private fun isDebuggableApp(packageName: String): Boolean = try {
        val pm = context.packageManager
        val appInfo = pm.getApplicationInfo(packageName, 0)
        (appInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0
    } catch (e: Exception) {
        Log.e(TAG, "Error checking debuggable for $packageName", e)
        false
    }

    private fun isAdbConnected(): Boolean = try {
        val process = Runtime.getRuntime().exec("adb devices")
        val output = process.inputStream.bufferedReader().use { it.readText() }
        process.waitFor()
        output.contains("device")
    } catch (e: Exception) {
        false
    }
}

@AssistedFactory
interface LogReaderFactory {
    fun create(context: Context): LogReader
}