package com.cap.mvi_demo.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.cap.mvi_demo.data.database.DatabaseTypeConverters
import com.cap.mvi_demo.features.auth.data.local.dao.UserDao
import com.cap.mvi_demo.features.auth.data.local.entities.UserEntity

/**
 * Main application database following Clean Architecture + MVI principles
 * Completely self-contained within app module - no external dependencies
 */
@Database(
    entities = [
        UserEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(DatabaseTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {

    /**
     * Provides access to User DAO for authentication features
     */
    abstract fun userDao(): UserDao
}
