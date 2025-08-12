package com.msa.appinspector.core

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

/**
 * ابزارهای عمومی برای پروژه
 *
 * این کلاس شامل روش‌های مفید برای کار با فایل‌ها، تبدیل تصاویر، و سایر عملیات عمومی است.
 */
object Utils {
    private const val TAG = "Utils"

    /**
     * تبدیل Drawable به Bitmap
     */
    fun drawableToBitmap(drawable: Drawable): Bitmap {
        if (drawable is BitmapDrawable) {
            return drawable.bitmap
        }

        val width = Math.max(1, drawable.intrinsicWidth)
        val height = Math.max(1, drawable.intrinsicHeight)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }

    /**
     * ذخیره Bitmap در یک فایل
     */
    fun saveBitmapToFile(bitmap: Bitmap, file: File): Boolean {
        return try {
            val outputStream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
            outputStream.flush()
            outputStream.close()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error saving bitmap to file", e)
            false
        }
    }

    /**
     * دریافت آیکون اپلیکیشن به عنوان Bitmap
     */
    fun getAppIconAsBitmap(context: Context, packageName: String): Bitmap? {
        return try {
            val drawable = context.packageManager.getApplicationIcon(packageName)
            drawableToBitmap(drawable)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting app icon for $packageName", e)
            null
        }
    }

    /**
     * بررسی می‌کند که آیا اپلیکیشن دیباگ‌شده است یا خیر
     */
    fun isAppDebuggable(context: Context, packageName: String): Boolean {
        return try {
            val applicationInfo = context.packageManager.getApplicationInfo(
                packageName,
                PackageManager.GET_META_DATA
            )
            (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        } catch (e: Exception) {
            Log.e(TAG, "Error checking debuggable for $packageName", e)
            false
        }
    }

    /**
     * تبدیل تاریخ به رشته خوانا
     */
    fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    /**
     * تبدیل حجم فایل به رشته خوانا
     */
    fun formatFileSize(sizeInBytes: Long): String {
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        var size = sizeInBytes.toDouble()
        var unitIndex = 0

        while (size >= 1024 && unitIndex < units.size - 1) {
            size /= 1024
            unitIndex++
        }

        return String.format("%.2f %s", size, units[unitIndex])
    }

    /**
     * بررسی می‌کند که آیا دستگاه به اینترنت متصل است یا خیر
     */
    fun isNetworkConnected(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
        val activeNetwork = connectivityManager.activeNetwork
        return activeNetwork != null
    }

    /**
     * ایجاد یک فایل موقت با پسوند مشخص
     */
    fun createTempFile(context: Context, prefix: String, suffix: String): File {
        return File.createTempFile(prefix, suffix, context.cacheDir)
    }

    /**
     * حذف فایل‌های قدیمی‌تر از یک تاریخ خاص
     */
    fun deleteOldFiles(directory: File, days: Int) {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -days)
        val cutoffTime = calendar.timeInMillis

        directory.listFiles()?.forEach { file ->
            if (file.lastModified() < cutoffTime) {
                file.delete()
            }
        }
    }
}