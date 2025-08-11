package com.cap.mvi_demo.di

import android.content.Context
import androidx.room.Room
import com.cap.mvi_demo.data.database.AppDatabase
import com.cap.mvi_demo.features.auth.data.local.dao.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Database dependency injection module following Clean Architecture + MVI principles
 * Completely self-contained within app module - no external dependencies
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private const val DATABASE_NAME = "mvi_demo_database"

    /**
     * Provides the main application database instance
     * Singleton ensures single database instance across the app
     */
    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            DATABASE_NAME
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    /**
     * Provides UserDao for authentication features
     * Depends on AppDatabase instance
     */
    @Provides
    fun provideUserDao(database: AppDatabase): UserDao {
        return database.userDao()
    }
}
