package com.msa.appinspector.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.msa.appinspector.domain.model.AppInfo

/**
 * موجودیت پایگاه داده برای نمایش اطلاعات یک اپلیکیشن
 *
 * این کلاس ساختار داده‌های ذخیره شده در پایگاه داده برای اطلاعات هر اپلیکیشن را تعریف می‌کند.
 */
@Entity(tableName = "app_info")
data class AppInfoEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val isDebuggable: Boolean,
    val isSystemApp: Boolean,
    val versionName: String,
    val versionCode: Long
) {
    /**
     * تبدیل این موجودیت به مدل دامنه
     */
    fun toDomainModel(): AppInfo {
        // توجه: در اینجا نمی‌توانیم icon را تبدیل کنیم چون در پایگاه داده ذخیره نمی‌شود
        // آیکون باید در زمان اجرا از طریق PackageManager دریافت شود
        return AppInfo(
            packageName = packageName,
            appName = appName,
            icon = TODO("Icon must be loaded at runtime"), // در عملیات واقعی از PackageManager استفاده می‌شود
            isDebuggable = isDebuggable,
            isSystemApp = isSystemApp,
            versionName = versionName,
            versionCode = versionCode
        )
    }
}

/**
 * تبدیل مدل دامنه به موجودیت پایگاه داده
 */
fun AppInfo.toEntity(): AppInfoEntity {
    return AppInfoEntity(
        packageName = packageName,
        appName = appName,
        isDebuggable = isDebuggable,
        isSystemApp = isSystemApp,
        versionName = versionName,
        versionCode = versionCode
    )
}