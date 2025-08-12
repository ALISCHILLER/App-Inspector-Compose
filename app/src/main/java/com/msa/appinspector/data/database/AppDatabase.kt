package com.msa.appinspector.data.database

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.msa.appinspector.data.database.dao.AppInfoDao
import com.msa.appinspector.data.database.dao.LogDao
import com.msa.appinspector.data.database.entities.LogEntity
import com.msa.appinspector.data.database.entities.AppInfoEntity
import com.msa.appinspector.di.ApplicationScope
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Singleton

/**
 * پایگاه داده اصلی برنامه که تمام داده‌های لاگ و اطلاعات اپلیکیشن‌ها را ذخیره می‌کند.
 *
 * این کلاس از Room Database برای مدیریت پایگاه داده SQLite استفاده می‌کند.
 *
 * @property logDao دسترسی به عملیات‌های مربوط به لاگ‌ها
 * @property appInfoDao دسترسی به عملیات‌های مربوط به اطلاعات اپلیکیشن‌ها
 */
@Database(
    entities = [
        LogEntity::class,
        AppInfoEntity::class
    ],
    version = 3,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    /**
     * دسترسی به عملیات‌های مربوط به لاگ‌ها
     */
    abstract fun logDao(): LogDao

    /**
     * دسترسی به عملیات‌های مربوط به اطلاعات اپلیکیشن‌ها
     */
    abstract fun appInfoDao(): AppInfoDao

    /**
     * ایجاد یا دریافت نمونه از پایگاه داده
     *
     * @param context کانتکست اپلیکیشن
     * @param applicationScope حوزه هم‌زمانی برای عملیات‌های پس‌زمینه
     * @return نمونه پایگاه داده
     */
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(
            @ApplicationContext context: Context,
            applicationScope: CoroutineScope
        ): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_inspector.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .addCallback(AppDatabaseCallback(applicationScope))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        /**
         * مایگریشن از نسخه 1 به نسخه 2:
         * - افزودن ستون packageName به جدول logs
         */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE logs ADD COLUMN packageName TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        /**
         * مایگریشن از نسخه 2 به نسخه 3:
         * - افزودن جدول جدید برای اطلاعات اپلیکیشن‌ها
         * - ایجاد ایندکس برای بهبود عملکرد
         */
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // ایجاد جدول جدید برای اطلاعات اپلیکیشن‌ها
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS app_info (" +
                            "packageName TEXT PRIMARY KEY NOT NULL, " +
                            "appName TEXT NOT NULL, " +
                            "isDebuggable INTEGER NOT NULL, " +
                            "isSystemApp INTEGER NOT NULL, " +
                            "versionName TEXT NOT NULL, " +
                            "versionCode INTEGER NOT NULL)"
                )

                // ایجاد ایندکس برای ستون packageName در جدول logs
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_logs_packageName ON logs (packageName)"
                )
            }
        }
    }

    /**
     * کالبک‌های پایگاه داده برای انجام عملیات‌های اولیه
     */
    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            // مقداردهی اولیه با تنظیمات پیش‌فرض
            scope.launch {
                initializeDefaultPatterns()
            }
        }

        /**
         * مقداردهی اولیه الگوهای پیش‌فرض برای تحلیل لاگ‌ها
         */
        private suspend fun initializeDefaultPatterns() {
            // کد مقداردهی اولیه الگوهای پیش‌فرض
            // این قسمت در عملیات‌های واقعی پیاده‌سازی می‌شود
        }
    }
}