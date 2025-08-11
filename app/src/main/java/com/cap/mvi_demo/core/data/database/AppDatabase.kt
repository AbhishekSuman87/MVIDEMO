package com.cap.mvi_demo.core.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.cap.mvi_demo.core.constants.AppConstants
import com.cap.mvi_demo.core.data.database.entities.AppInfoEntity

/**
 * Room database for the MVI Demo application
 * Following Clean Architecture principles with proper abstraction
 */
@Database(
    entities = [
        AppInfoEntity::class  // Placeholder entity - can be replaced with actual entities
    ],
    version = AppConstants.DATABASE_VERSION,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // TODO: Add your DAOs here as you create them
    // Example: abstract fun userDao(): UserDao
    // Example: abstract fun tokenDao(): TokenDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    AppConstants.DATABASE_NAME
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
