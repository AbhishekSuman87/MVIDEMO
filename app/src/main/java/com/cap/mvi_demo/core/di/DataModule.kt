/**
 * Data module providing modern data storage solutions
 * Uses DataStore instead of SharedPreferences and Room for local database
 */
package com.cap.mvi_demo.core.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.cap.mvi_demo.core.constants.AppConstants
import com.cap.mvi_demo.core.data.database.AppDatabase
import com.cap.mvi_demo.features.auth.data.repository.AuthRepositoryImpl
import com.cap.mvi_demo.features.auth.data.repository.DataStoreTokenRepository
import com.cap.mvi_demo.features.auth.data.repository.DataStoreUserRepository
import com.cap.mvi_demo.features.auth.domain.repositories.AuthRepository
import com.cap.mvi_demo.features.auth.domain.repositories.TokenRepository
import com.cap.mvi_demo.features.auth.domain.repositories.UserRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import javax.inject.Qualifier
import javax.inject.Singleton

// DataStore extension for preferences
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

/**
 * Qualifiers for different dispatcher types
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class MainDispatcher

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DefaultDispatcher

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    /**
     * Provides coroutine dispatchers for different use cases
     */
    @Provides
    @IoDispatcher
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO

    @Provides
    @MainDispatcher
    fun provideMainDispatcher(): CoroutineDispatcher = Dispatchers.Main

    @Provides
    @DefaultDispatcher
    fun provideDefaultDispatcher(): CoroutineDispatcher = Dispatchers.Default

    /**
     * Provides default unqualified CoroutineDispatcher for general use
     * Maps to IO dispatcher for most repository operations
     */
    @Provides
    @Singleton
    fun provideCoroutineDispatcher(): CoroutineDispatcher = Dispatchers.IO

    /**
     * Provides modern DataStore for preferences storage
     * Replaces SharedPreferences with better performance and type safety
     */
    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> {
        return context.dataStore
    }

    /**
     * Provides encrypted shared preferences for sensitive data
     * Uses Android Security library for encryption
     */
    @Provides
    @Singleton
    fun provideEncryptedSharedPreferences(
        @ApplicationContext context: Context
    ): android.content.SharedPreferences {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        return EncryptedSharedPreferences.create(
            context,
            "secure_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    /**
     * Provides Room database for local data persistence
     */
    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppConstants.DATABASE_NAME
        )
        .fallbackToDestructiveMigration()
        .build()
    }
}

/**
 * Repository binding module following Dependency Inversion Principle
 * Binds concrete implementations to abstract interfaces
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        dataStoreUserRepository: DataStoreUserRepository
    ): UserRepository

    @Binds
    @Singleton
    abstract fun bindTokenRepository(
        dataStoreTokenRepository: DataStoreTokenRepository
    ): TokenRepository
}
