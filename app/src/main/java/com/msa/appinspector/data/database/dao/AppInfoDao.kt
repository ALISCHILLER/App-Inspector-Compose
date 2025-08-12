package com.msa.appinspector.data.database.dao

import androidx.room.*
import com.msa.appinspector.data.database.entities.AppInfoEntity

/**
 * Data Access Object برای مدیریت عملیات‌های مربوط به اطلاعات اپلیکیشن‌ها
 *
 * این DAO تمام عملیات‌های مورد نیاز برای ذخیره، دریافت و مدیریت اطلاعات اپلیکیشن‌ها را فراهم می‌کند.
 */
@Dao
interface AppInfoDao {

    /**
     * دریافت اطلاعات یک اپلیکیشن خاص
     *
     * @param packageName نام پکیج اپلیکیشن
     * @return اطلاعات اپلیکیشن
     */
    @Query("SELECT * FROM app_info WHERE packageName = :packageName")
    suspend fun getAppInfo(packageName: String): AppInfoEntity?

    /**
     * دریافت اطلاعات تمام اپلیکیشن‌های نصب شده
     *
     * @return لیست اطلاعات اپلیکیشن‌ها
     */
    @Query("SELECT * FROM app_info ORDER BY appName COLLATE NOCASE ASC")
    suspend fun getAllAppInfo(): List<AppInfoEntity>

    /**
     * دریافت اطلاعات اپلیکیشن‌های دیباگ‌شده
     *
     * @return لیست اطلاعات اپلیکیشن‌های دیباگ‌شده
     */
    @Query("SELECT * FROM app_info WHERE isDebuggable = 1 ORDER BY appName COLLATE NOCASE ASC")
    suspend fun getDebuggableAppInfo(): List<AppInfoEntity>

    /**
     * دریافت اطلاعات اپلیکیشن‌های سیستمی
     *
     * @return لیست اطلاعات اپلیکیشن‌های سیستمی
     */
    @Query("SELECT * FROM app_info WHERE isSystemApp = 1 ORDER BY appName COLLATE NOCASE ASC")
    suspend fun getSystemAppInfo(): List<AppInfoEntity>

    /**
     * دریافت اطلاعات اپلیکیشن‌هایی که لاگ‌هایی دارند
     *
     * @return لیست اطلاعات اپلیکیشن‌ها
     */
    @Query("SELECT * FROM app_info WHERE packageName IN (SELECT DISTINCT packageName FROM logs) ORDER BY appName COLLATE NOCASE ASC")
    suspend fun getAppsWithLogs(): List<AppInfoEntity>

    /**
     * درج یا به‌روزرسانی اطلاعات یک اپلیکیشن
     *
     * @param appInfo اطلاعات اپلیکیشن
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(appInfo: AppInfoEntity)

    /**
     * درج یا به‌روزرسانی اطلاعات چندین اپلیکیشن
     *
     * @param appInfoList لیست اطلاعات اپلیکیشن‌ها
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateAll(appInfoList: List<AppInfoEntity>)

    /**
     * حذف اطلاعات یک اپلیکیشن
     *
     * @param packageName نام پکیج اپلیکیشن
     */
    @Query("DELETE FROM app_info WHERE packageName = :packageName")
    suspend fun deleteAppInfo(packageName: String)

    /**
     * حذف اطلاعات اپلیکیشن‌هایی که دیگر نصب نیستند
     *
     * @param installedPackageNames لیست نام پکیج‌های نصب شده
     */
    @Query("DELETE FROM app_info WHERE packageName NOT IN (:installedPackageNames)")
    suspend fun deleteUninstalledApps(installedPackageNames: List<String>)

    /**
     * دریافت تعداد کل اپلیکیشن‌ها
     */
    @Query("SELECT COUNT(*) FROM app_info")
    suspend fun getTotalAppCount(): Int

    /**
     * دریافت تعداد اپلیکیشن‌های دیباگ‌شده
     */
    @Query("SELECT COUNT(*) FROM app_info WHERE isDebuggable = 1")
    suspend fun getDebuggableAppCount(): Int
}