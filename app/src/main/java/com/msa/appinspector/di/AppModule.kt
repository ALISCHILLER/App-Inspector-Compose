package com.msa.appinspector.di

import android.content.Context
import androidx.room.Room
import com.msa.appinspector.core.logging.LogReader
import com.msa.appinspector.data.database.AppDatabase
import com.msa.appinspector.data.repository.LogRepository
import com.msa.appinspector.data.repository.AppRepository
import com.msa.appinspector.domain.repository.AppRepositoryInterface
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import javax.inject.Qualifier
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
        applicationScope: CoroutineScope
    ): AppDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "app_inspector.db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideLogRepository(
        database: AppDatabase
    ): LogRepository {
        return LogRepository(database)
    }

    @Provides
    @Singleton
    fun provideAppRepository(
        @ApplicationContext context: Context,
        database: AppDatabase
    ): AppRepository {
        return AppRepository(context, database)
    }

    @Provides
    @Singleton
    fun provideLogReaderFactory(): LogReaderFactory {
        return object : LogReaderFactory {
            override fun create(context: Context): LogReader {
                return LogReader(context)
            }
        }
    }

    @Provides
    @ApplicationScope
    fun provideApplicationScope(): CoroutineScope {
        return CoroutineScope(SupervisorJob())
    }
}

@Retention(AnnotationRetention.RUNTIME)
@Qualifier
annotation class ApplicationScope