package com.msa.appinspector.data.database

import android.content.Context
import androidx.startup.Initializer
import com.msa.appinspector.core.root.RootUtils
import com.msa.appinspector.data.database.dao.AppInfoDao
import com.msa.appinspector.data.repository.AppRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * اینیشیالایزر برای مقداردهی اولیه پایگاه داده
 *
 * این کلاس در زمان شروع اپلیکیشن اجرا می‌شود و پایگاه داده را مقداردهی اولیه می‌کند.
 */
class DatabaseInitializer : Initializer<Unit> {

    override fun create(context: Context) {
        // در اینجا می‌توانیم عملیات‌های اولیه پایگاه داده را انجام دهیم
        // مثلاً درج تنظیمات پیش‌فرض یا به‌روزرسانی اطلاعات اپلیکیشن‌ها
    }

    override fun dependencies(): List<Class<out Initializer<*>>> {
        return listOf(RootUtilsInitializer::class.java)
    }
}

/**
 * اینیشیالایزر برای بررسی دسترسی روت
 *
 * این کلاس قبل از DatabaseInitializer اجرا می‌شود تا بررسی کند که آیا دستگاه روت شده است یا خیر.
 */
class RootUtilsInitializer : Initializer<Unit> {

    override fun create(context: Context) {
        // بررسی دسترسی روت در زمان شروع اپلیکیشن
        if (com.msa.appinspector.core.root.RootUtils.isRooted()) {
            // می‌توانیم تنظیمات مربوط به روت را فعال کنیم
        }
    }

    override fun dependencies(): List<Class<out Initializer<*>>> {
        return emptyList()
    }
}