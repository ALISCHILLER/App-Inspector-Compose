package com.msa.appinspector.core.root

import android.util.Log
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.io.File

/**
 * ابزارهای مربوط به بررسی و استفاده از دسترسی روت
 *
 * این کلاس روش‌هایی برای بررسی وجود روت و اجرای دستورات با دسترسی روت فراهم می‌کند.
 */
object RootUtils {
    private const val TAG = "RootUtils"
    private var isRooted: Boolean? = null
    private var isRootAccessSafe: Boolean? = null

    /**
     * بررسی می‌کند که آیا دستگاه روت شده است یا خیر
     */
    fun isRooted(): Boolean {
        return isRooted ?: run {
            val result = try {
                // بررسی وجود فایل‌های روت
                val suPaths = arrayOf(
                    "/system/bin/su",
                    "/system/xbin/su",
                    "/sbin/su",
                    "/system/sbin/su",
                    "/data/local/xbin/su",
                    "/data/local/bin/su",
                    "/system/sd/xbin/su",
                    "/system/bin/failsafe/su",
                    "/data/local/su"
                )

                suPaths.any { File(it).exists() } || hasSuInPath()
            } catch (e: Exception) {
                Log.e(TAG, "Error checking root status", e)
                false
            }
            isRooted = result
            result
        }
    }

    /**
     * بررسی می‌کند که آیا su در PATH وجود دارد
     */
    private fun hasSuInPath(): Boolean {
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("which", "su"))
            val output = process.inputStream.bufferedReader().use { it.readText() }
            process.waitFor()
            output.isNotBlank()
        } catch (e: IOException) {
            false
        } catch (e: InterruptedException) {
            false
        }
    }

    /**
     * دریافت نسخه su
     */
    fun getSuVersion(): String {
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("su", "-v"))
            val output = process.inputStream.bufferedReader().use { it.readText() }
            process.waitFor()
            output.trim()
        } catch (e: Exception) {
            "N/A"
        }
    }

    /**
     * بررسی می‌کند که آیا دسترسی روت ایمن است یا خیر
     * (برای جلوگیری از استفاده از ابزارهای مخرب روت)
     */
    fun isRootAccessSafe(): Boolean {
        return isRootAccessSafe ?: run {
            val suVersion = getSuVersion().lowercase()
            val result = suVersion.contains("magisk") ||
                    suVersion.contains("superuser") ||
                    suVersion.contains("koush")
            isRootAccessSafe = result
            result
        }
    }

    /**
     * اجرای یک دستور با دسترسی روت
     *
     * @param command دستور مورد نظر
     * @return خروجی دستور یا null در صورت خطا
     */
    fun runAsRoot(command: String): String? {
        if (!isRooted()) {
            return null
        }

        return try {
            val process = Runtime.getRuntime().exec(arrayOf("su", "-c", command))
            val output = process.inputStream.bufferedReader().use { it.readText() }
            process.waitFor()
            output
        } catch (e: Exception) {
            Log.e(TAG, "Error executing root command: $command", e)
            null
        }
    }

    /**
     * بررسی می‌کند که آیا یک فایل قابل خواندن با دسترسی روت است یا خیر
     */
    fun canReadWithRoot(filePath: String): Boolean {
        if (!isRooted()) {
            return false
        }

        return try {
            val process = Runtime.getRuntime().exec(arrayOf("su", "-c", "cat $filePath"))
            val exitCode = process.waitFor()
            exitCode == 0
        } catch (e: Exception) {
            false
        }
    }

    /**
     * بررسی می‌کند که آیا یک فایل قابل نوشتن با دسترسی روت است یا خیر
     */
    fun canWriteWithRoot(filePath: String): Boolean {
        if (!isRooted()) {
            return false
        }

        return try {
            val process = Runtime.getRuntime().exec(arrayOf("su", "-c", "echo test > $filePath"))
            val exitCode = process.waitFor()
            exitCode == 0
        } catch (e: Exception) {
            false
        }
    }

    /**
     * پاک‌سازی کش روت
     * (برای زمانی که وضعیت روت تغییر می‌کند)
     */
    fun clearCache() {
        isRooted = null
        isRootAccessSafe = null
    }
}