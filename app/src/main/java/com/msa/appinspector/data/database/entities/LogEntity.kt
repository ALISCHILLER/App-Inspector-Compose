package com.msa.appinspector.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.msa.appinspector.domain.model.LogEntry

/**
 * موجودیت پایگاه داده برای نمایش یک ورودی لاگ
 *
 * این کلاس ساختار داده‌های ذخیره شده در پایگاه داده برای هر ورودی لاگ را تعریف می‌کند.
 */
@Entity(tableName = "logs")
data class LogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val pid: Int,
    val tid: Int,
    val level: String,
    val tag: String,
    val message: String,
    val packageName: String,
    val detectedPatterns: List<String> = emptyList(),
    val isAnomaly: Boolean = false
) {
    /**
     * تبدیل این موجودیت به مدل دامنه
     */
    fun toDomainModel(): LogEntry {
        return LogEntry(
            id = id.toString(),
            timestamp = timestamp,
            pid = pid,
            tid = tid,
            level = level,
            tag = tag,
            message = message,
            packageName = packageName,
            detectedPatterns = detectedPatterns,
            isAnomaly = isAnomaly
        )
    }
}

/**
 * تبدیل مدل دامنه به موجودیت پایگاه داده
 */
fun LogEntry.toEntity(): LogEntity {
    return LogEntity(
        timestamp = timestamp,
        pid = pid,
        tid = tid,
        level = level,
        tag = tag,
        message = message,
        packageName = packageName,
        detectedPatterns = detectedPatterns,
        isAnomaly = isAnomaly
    )
}