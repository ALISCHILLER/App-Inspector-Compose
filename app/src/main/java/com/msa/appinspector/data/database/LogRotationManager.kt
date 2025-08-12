package com.msa.appinspector.data.database

import android.content.Context
import com.msa.appinspector.data.database.dao.LogDao
import com.msa.appinspector.di.ApplicationScope
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

/**
 * مدیریت چرخش و پاک‌سازی لاگ‌های قدیمی
 *
 * این کلاس مسئول مدیریت حجم لاگ‌ها و پاک‌سازی لاگ‌های قدیمی است.
 */
@Singleton
class LogRotationManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val logDao: LogDao,
    @ApplicationScope private val applicationScope: CoroutineScope
) {

    /**
     * تعداد روزهای نگهداری لاگ‌ها (به صورت پیش‌فرض 30 روز)
     */
    private val LOG_RETENTION_DAYS = 30

    /**
     * حداکثر تعداد لاگ‌های قابل نگهداری (به صورت پیش‌فرض 100,000)
     */
    private val MAX_LOG_COUNT = 100000

    /**
     * چرخش لاگ‌ها - پاک‌سازی لاگ‌های قدیمی و محدود کردن حجم
     */
    fun rotateLogs() {
        applicationScope.launch {
            // پاک‌سازی لاگ‌های قدیمی‌تر از LOG_RETENTION_DAYS روز
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, -LOG_RETENTION_DAYS)
            val retentionTimestamp = calendar.timeInMillis

            logDao.deleteOldLogs(retentionTimestamp)

            // بررسی تعداد کل لاگ‌ها و پاک‌سازی اگر بیش از حد مجاز باشد
            val totalLogCount = logDao.getTotalLogCount()
            if (totalLogCount > MAX_LOG_COUNT) {
                // پاک‌سازی 10% از قدیمی‌ترین لاگ‌ها
                val logsToDelete = (totalLogCount * 0.1).toInt()
                deleteOldestLogs(logsToDelete)
            }
        }
    }

    /**
     * پاک‌سازی قدیمی‌ترین لاگ‌ها
     *
     * @param count تعداد لاگ‌هایی که باید پاک شوند
     */
    private suspend fun deleteOldestLogs(count: Int) {
        // دریافت قدیمی‌ترین لاگ‌ها
        val oldestLogs = logDao.getOldestLogs(count)
        if (oldestLogs.isNotEmpty()) {
            // پاک‌سازی قدیمی‌ترین لاگ‌ها
            logDao.deleteLogs(oldestLogs.map { it.id })
        }
    }

    /**
     * پاک‌سازی لاگ‌های قدیمی برای یک اپلیکیشن خاص
     *
     * @param packageName نام پکیج اپلیکیشن
     */
    fun rotateLogsForPackage(packageName: String) {
        applicationScope.launch {
            // پاک‌سازی لاگ‌های قدیمی‌تر از LOG_RETENTION_DAYS روز برای اپلیکیشن خاص
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, -LOG_RETENTION_DAYS)
            val retentionTimestamp = calendar.timeInMillis

            logDao.deleteOldLogsForPackage(packageName, retentionTimestamp)

            // بررسی تعداد لاگ‌های اپلیکیشن و پاک‌سازی اگر بیش از حد مجاز باشد
            val logCount = logDao.getLogCountForPackage(packageName)
            if (logCount > MAX_LOG_COUNT / 10) { // حد مجاز برای هر اپلیکیشن
                // پاک‌سازی 20% از قدیمی‌ترین لاگ‌های اپلیکیشن
                val logsToDelete = (logCount * 0.2).toInt()
                deleteOldestLogsForPackage(packageName, logsToDelete)
            }
        }
    }

    /**
     * پاک‌سازی قدیمی‌ترین لاگ‌ها برای یک اپلیکیشن خاص
     *
     * @param packageName نام پکیج اپلیکیشن
     * @param count تعداد لاگ‌هایی که باید پاک شوند
     */
    private suspend fun deleteOldestLogsForPackage(packageName: String, count: Int) {
        // دریافت قدیمی‌ترین لاگ‌ها برای اپلیکیشن خاص
        val oldestLogs = logDao.getOldestLogsForPackage(packageName, count)
        if (oldestLogs.isNotEmpty()) {
            // پاک‌سازی قدیمی‌ترین لاگ‌ها
            logDao.deleteLogs(oldestLogs.map { it.id })
        }
    }
}