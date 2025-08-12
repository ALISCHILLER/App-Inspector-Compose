package com.msa.appinspector.core

import android.content.Context
import com.msa.appinspector.core.root.RootUtils
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * ماژول دیگر برای ارائه وابستگی‌های لایه هسته‌ای
 *
 * این ماژول وابستگی‌های مربوط به لایه هسته‌ای پروژه را ارائه می‌دهد.
 */
@Module
@InstallIn(SingletonComponent::class)
object CoreModule {

    /**
     * ارائه Context اپلیکیشن
     */
    @Singleton
    @Provides
    fun provideAppContext(@ApplicationContext context: Context): Context {
        return context
    }

    /**
     * ارائه ابزارهای روت
     */
    @Singleton
    @Provides
    fun provideRootUtils(): RootUtils {
        return RootUtils
    }

    /**
     * ارائه ابزارهای عمومی
     */
    @Singleton
    @Provides
    fun provideUtils(): Utils {
        return Utils
    }
}