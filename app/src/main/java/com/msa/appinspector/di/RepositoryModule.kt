package com.msa.appinspector.di

import com.msa.appinspector.core.LogRepository
import com.msa.appinspector.data.database.dao.LogDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Singleton
    @Provides
    fun provideLogRepository(logDao: LogDao): LogRepository {
        return LogRepository(logDao)
    }
}