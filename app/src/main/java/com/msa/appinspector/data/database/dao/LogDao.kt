package com.msa.appinspector.data.database.dao

import androidx.room.*
import com.msa.appinspector.data.database.entities.LogEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object برای مدیریت عملیات‌های مربوط به لاگ‌ها
 *
 * این DAO تمام عملیات‌های مورد نیاز برای ذخیره، دریافت و مدیریت لاگ‌ها را فراهم می‌کند.
 */
@Dao
interface LogDao {

    /**
     * دریافت تمام لاگ‌های یک اپلیکیشن خاص
     *
     * @param packageName نام پکیج اپلیکیشن
     * @param limit تعداد محدودیت نتایج
     * @return جریانی از لاگ‌ها
     */
    @Query("SELECT * FROM logs WHERE packageName = :packageName ORDER BY timestamp DESC LIMIT :limit")
    fun getLogsForPackage(packageName: String, limit: Int): Flow<List<LogEntity>>

    /**
     * دریافت لاگ‌های یک اپلیکیشن با سطوح خاص
     *
     * @param packageName نام پکیج اپلیکیشن
     * @param levels لیست سطوح مورد نظر
     * @param limit تعداد محدودیت نتایج
     * @return جریانی از لاگ‌ها
     */
    @Query("SELECT * FROM logs WHERE packageName = :packageName AND level IN (:levels) ORDER BY timestamp DESC LIMIT :limit")
    fun getFilteredLogsForPackage(packageName: String, levels: List<String>, limit: Int): Flow<List<LogEntity>>

    /**
     * دریافت لاگ‌هایی که شامل الگوهای خاصی هستند
     *
     * @param packageName نام پکیج اپلیکیشن
     * @param patternIds لیست شناسه‌های الگوها
     * @param limit تعداد محدودیت نتایج
     * @return جریانی از لاگ‌ها
     */
    @Query("SELECT * FROM logs WHERE packageName = :packageName AND detectedPatterns LIKE '%' || :patternIds || '%' ORDER BY timestamp DESC LIMIT :limit")
    fun getLogsWithPattern(packageName: String, patternIds: List<String>, limit: Int): Flow<List<LogEntity>>

    /**
     * دریافت آمار لاگ‌ها برای یک اپلیکیشن خاص
     *
     * @param packageName نام پکیج اپلیکیشن
     * @return آمار لاگ‌ها شامل تعداد کل و تعداد بر اساس سطح
     */
    @Query("SELECT " +
            "COUNT(*) as totalLogs, " +
            "SUM(CASE WHEN level = 'ERROR' THEN 1 ELSE 0 END) as errorCount, " +
            "SUM(CASE WHEN level = 'WARN' THEN 1 ELSE 0 END) as warningCount, " +
            "SUM(CASE WHEN level = 'INFO' THEN 1 ELSE 0 END) as infoCount, " +
            "SUM(CASE WHEN level = 'DEBUG' THEN 1 ELSE 0 END) as debugCount, " +
            "SUM(CASE WHEN level = 'VERBOSE' THEN 1 ELSE 0 END) as verboseCount " +
            "FROM logs WHERE packageName = :packageName")
    suspend fun getLogStatistics(packageName: String): LogStatistics

    /**
     * دریافت تعداد الگوهای تشخیص داده شده برای یک اپلیکیشن
     *
     * @param packageName نام پکیج اپلیکیشن
     * @return لیستی از الگوها و تعداد هر کدام
     */
    @Query("SELECT detectedPatterns as pattern, COUNT(*) as count " +
            "FROM logs " +
            "WHERE packageName = :packageName " +
            "GROUP BY detectedPatterns " +
            "ORDER BY count DESC")
    suspend fun getPatternCounts(packageName: String): List<PatternCount>

    /**
     * درج یک لاگ جدید
     *
     * @param log لاگ مورد نظر
     * @return شناسه لاگ درج شده
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(log: LogEntity): Long

    /**
     * درج چندین لاگ جدید
     *
     * @param logs لیست لاگ‌های مورد نظر
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(logs: List<LogEntity>)

    /**
     * حذف تمام لاگ‌های یک اپلیکیشن خاص
     *
     * @param packageName نام پکیج اپلیکیشن
     */
    @Query("DELETE FROM logs WHERE packageName = :packageName")
    suspend fun clearLogsForPackage(packageName: String)

    /**
     * حذف لاگ‌های قدیمی‌تر از یک تاریخ خاص
     *
     * @param timestamp تاریخ مرجع
     */
    @Query("DELETE FROM logs WHERE timestamp < :timestamp")
    suspend fun deleteOldLogs(timestamp: Long)

    /**
     * دریافت تعداد کل لاگ‌ها
     */
    @Query("SELECT COUNT(*) FROM logs")
    suspend fun getTotalLogCount(): Int

    /**
     * دریافت تعداد لاگ‌ها برای یک اپلیکیشن خاص
     *
     * @param packageName نام پکیج اپلیکیشن
     */
    @Query("SELECT COUNT(*) FROM logs WHERE packageName = :packageName")
    suspend fun getLogCountForPackage(packageName: String): Int

    /**
     * دریافت لاگ‌های اخیر برای همه اپلیکیشن‌ها
     *
     * @param limit تعداد محدودیت نتایج
     * @return لیست لاگ‌های اخیر
     */
    @Query("SELECT * FROM logs ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentLogs(limit: Int): Flow<List<LogEntity>>

    /**
     * دریافت الگوهای تشخیص داده شده برای یک اپلیکیشن خاص
     *
     * @param packageName نام پکیج اپلیکیشن
     * @return لیست الگوهای تشخیص داده شده
     */
    @Query("SELECT DISTINCT detectedPatterns FROM logs WHERE packageName = :packageName AND detectedPatterns != '[]'")
    suspend fun getDetectedPatterns(packageName: String): List<String>

    // --- روش‌های اضافی برای مدیریت چرخش لاگ‌ها ---

    /**
     * دریافت قدیمی‌ترین لاگ‌ها
     *
     * @param limit تعداد محدودیت نتایج
     * @return لیست قدیمی‌ترین لاگ‌ها
     */
    @Query("SELECT * FROM logs ORDER BY timestamp ASC LIMIT :limit")
    suspend fun getOldestLogs(limit: Int): List<LogEntity>

    /**
     * دریافت قدیمی‌ترین لاگ‌ها برای یک اپلیکیشن خاص
     *
     * @param packageName نام پکیج اپلیکیشن
     * @param limit تعداد محدودیت نتایج
     * @return لیست قدیمی‌ترین لاگ‌ها
     */
    @Query("SELECT * FROM logs WHERE packageName = :packageName ORDER BY timestamp ASC LIMIT :limit")
    suspend fun getOldestLogsForPackage(packageName: String, limit: Int): List<LogEntity>

    /**
     * حذف لاگ‌ها با شناسه‌های مشخص
     *
     * @param ids لیست شناسه‌های لاگ‌ها
     */
    @Query("DELETE FROM logs WHERE id IN (:ids)")
    suspend fun deleteLogs(ids: List<Long>)

    /**
     * حذف لاگ‌های قدیمی‌تر از یک تاریخ خاص برای یک اپلیکیشن خاص
     *
     * @param packageName نام پکیج اپلیکیشن
     * @param timestamp تاریخ مرجع
     */
    @Query("DELETE FROM logs WHERE packageName = :packageName AND timestamp < :timestamp")
    suspend fun deleteOldLogsForPackage(packageName: String, timestamp: Long)
}

/**
 * کلاس کمکی برای نگه‌داری آمار لاگ‌ها
 */
data class LogStatistics(
    val totalLogs: Int,
    val errorCount: Int,
    val warningCount: Int,
    val infoCount: Int,
    val debugCount: Int,
    val verboseCount: Int
)

/**
 * کلاس کمکی برای نگه‌داری تعداد الگوها
 */
data class PatternCount(
    val pattern: String,
    val count: Int
)