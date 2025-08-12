package com.msa.appinspector.data.database

import android.content.Context
import androidx.room.Room
import com.msa.appinspector.data.database.dao.LogDao
import com.msa.appinspector.data.database.dao.AppInfoDao
import com.msa.appinspector.di.ApplicationScope
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import javax.inject.Singleton

/**
 * ماژول دیگر برای ارائه وابستگی‌های مربوط به پایگاه داده
 *
 * این ماژول نمونه‌های مورد نیاز برای پایگاه داده و DAOها را ارائه می‌دهد.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /**
     * ارائه نمونه پایگاه داده
     */
    @Singleton
    @Provides
    fun provideAppDatabase(
        @ApplicationContext context: Context,
        @ApplicationScope applicationScope: CoroutineScope
    ): AppDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "app_inspector.db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    /**
     * ارائه LogDao
     */
    @Singleton
    @Provides
    fun provideLogDao(appDatabase: AppDatabase): LogDao {
        return appDatabase.logDao()
    }

    /**
     * ارائه AppInfoDao
     */
    @Singleton
    @Provides
    fun provideAppInfoDao(appDatabase: AppDatabase): AppInfoDao {
        return appDatabase.appInfoDao()
    }
}