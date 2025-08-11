package com.cap.mvi_demo.data.database

import androidx.room.TypeConverter
import java.util.Date

/**
 * Type converters for Room database following Clean Architecture + MVI principles
 * Handles conversion between complex types and database-storable primitives
 */
class DatabaseTypeConverters {

    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }

    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        return value?.joinToString(",")
    }

    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        return value?.split(",")?.filter { it.isNotEmpty() }
    }
}
