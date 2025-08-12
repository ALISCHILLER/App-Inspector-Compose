package com.msa.appinspector.data.database

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.*

/**
 * تبدیل‌کننده‌های نوع داده برای Room Database
 *
 * این کلاس تبدیل‌های لازم بین انواع داده‌های جاوا/کاتلین و SQLite را فراهم می‌کند.
 */
class Converters {
    private val gson = Gson()

    /**
     * تبدیل از Long به Date
     */
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    /**
     * تبدیل از Date به Long
     */
    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }

    /**
     * تبدیل از لیست رشته‌ها به رشته
     */
    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return gson.toJson(value)
    }

    /**
     * تبدیل از رشته به لیست رشته‌ها
     */
    @TypeConverter
    fun toStringList(value: String): List<String> {
        val listType = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, listType)
    }

    /**
     * تبدیل از Boolean به Int
     */
    @TypeConverter
    fun fromBoolean(value: Boolean): Int {
        return if (value) 1 else 0
    }

    /**
     * تبدیل از Int به Boolean
     */
    @TypeConverter
    fun toBoolean(value: Int): Boolean {
        return value != 0
    }
}