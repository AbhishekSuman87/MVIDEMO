/**
 * Modern DataStore-based repository implementations
 * Replaces SharedPreferences with better performance and type safety
 */
package com.cap.mvi_demo.features.auth.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import com.cap.mvi_demo.features.auth.domain.repositories.UserRepository
import com.cap.mvi_demo.features.auth.domain.repositories.TokenRepository
import com.cap.mvi_demo.features.auth.domain.entities.User
import com.cap.mvi_demo.core.constants.AppConstants
import com.cap.mvi_demo.core.domain.exceptions.DomainException
import com.cap.mvi_demo.core.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Modern UserRepository using DataStore for better performance
 * Provides reactive data access with Flow support
 */
@Singleton
class DataStoreUserRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    @IoDispatcher private val dispatcher: CoroutineDispatcher,
    private val json: Json
) : UserRepository {

    override suspend fun saveUser(user: User): Result<Unit> = withContext(dispatcher) {
        try {
            val userJson = json.encodeToString(user)
            dataStore.edit { preferences ->
                preferences[USER_DATA_KEY] = userJson
                preferences[USER_ID_KEY] = user.userId.toString()
                preferences[USER_EMAIL_KEY] = user.email
                preferences[USER_NAME_KEY] = user.name
                preferences[LAST_UPDATED_KEY] = System.currentTimeMillis()
            }
            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(DomainException.UnknownError("Failed to save user data: ${exception.message}"))
        }
    }

    override suspend fun getCurrentUser(): Result<User?> = withContext(dispatcher) {
        try {
            val preferences = dataStore.data.first()
            val userJson = preferences[USER_DATA_KEY]

            if (userJson != null) {
                val user = json.decodeFromString<User>(userJson)
                Result.success(user)
            } else {
                Result.success(null)
            }
        } catch (exception: Exception) {
            Result.failure(DomainException.UnknownError("Failed to retrieve user data: ${exception.message}"))
        }
    }

    override suspend fun updateUser(user: User): Result<Unit> = withContext(dispatcher) {
        try {
            // Update user data (same logic as saveUser for now)
            val userJson = json.encodeToString(user)
            dataStore.edit { preferences ->
                preferences[USER_DATA_KEY] = userJson
                preferences[USER_ID_KEY] = user.userId.toString()
                preferences[USER_EMAIL_KEY] = user.email
                preferences[USER_NAME_KEY] = user.name
                preferences[LAST_UPDATED_KEY] = System.currentTimeMillis()
            }
            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(DomainException.UnknownError("Failed to update user data: ${exception.message}"))
        }
    }

    override suspend fun deleteUser(): Result<Unit> = clearUserData()

    /**
     * Reactive user observation using Flow
     */
    fun observeCurrentUser() = dataStore.data.map { preferences ->
        try {
            val userJson = preferences[USER_DATA_KEY]
            userJson?.let { json.decodeFromString<User>(it) }
        } catch (exception: Exception) {
            null
        }
    }

    private suspend fun clearUserData(): Result<Unit> = withContext(dispatcher) {
        try {
            dataStore.edit { preferences ->
                preferences.remove(USER_DATA_KEY)
                preferences.remove(USER_ID_KEY)
                preferences.remove(USER_EMAIL_KEY)
                preferences.remove(USER_NAME_KEY)
                preferences.remove(LAST_UPDATED_KEY)
            }
            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(DomainException.UnknownError("Failed to clear user data: ${exception.message}"))
        }
    }

    companion object {
        private val USER_DATA_KEY = stringPreferencesKey("user_data")
        private val USER_ID_KEY = stringPreferencesKey("user_id")
        private val USER_EMAIL_KEY = stringPreferencesKey("user_email")
        private val USER_NAME_KEY = stringPreferencesKey("user_name")
        private val LAST_UPDATED_KEY = longPreferencesKey("last_updated")
    }
}

/**
 * Modern TokenRepository using DataStore with enhanced security
 */
@Singleton
class DataStoreTokenRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) : TokenRepository {

    override suspend fun saveTokens(
        accessToken: String,
        refreshToken: String
    ): Result<Unit> = withContext(dispatcher) {
        try {
            val currentTime = System.currentTimeMillis()
            dataStore.edit { preferences ->
                preferences[ACCESS_TOKEN_KEY] = accessToken
                preferences[REFRESH_TOKEN_KEY] = refreshToken
                preferences[TOKEN_SAVED_AT_KEY] = currentTime
                preferences[TOKEN_LAST_VERIFIED_KEY] = currentTime
                preferences[TOKEN_IS_VALID_KEY] = true
            }
            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(DomainException.UnknownError("Failed to save tokens: ${exception.message}"))
        }
    }

    override suspend fun getAccessToken(): Result<String?> = withContext(dispatcher) {
        try {
            val preferences = dataStore.data.first()
            val token = preferences[ACCESS_TOKEN_KEY]

            if (token != null && isTokenStillValid(preferences)) {
                Result.success(token)
            } else {
                Result.success(null)
            }
        } catch (exception: Exception) {
            Result.failure(DomainException.UnknownError("Failed to retrieve access token: ${exception.message}"))
        }
    }

    override suspend fun getRefreshToken(): Result<String?> = withContext(dispatcher) {
        try {
            val preferences = dataStore.data.first()
            val token = preferences[REFRESH_TOKEN_KEY]

            if (token != null) {
                Result.success(token)
            } else {
                Result.success(null)
            }
        } catch (exception: Exception) {
            Result.failure(DomainException.UnknownError("Failed to retrieve refresh token: ${exception.message}"))
        }
    }

    override suspend fun clearTokens(): Result<Unit> = withContext(dispatcher) {
        try {
            dataStore.edit { preferences ->
                preferences.remove(ACCESS_TOKEN_KEY)
                preferences.remove(REFRESH_TOKEN_KEY)
                preferences.remove(TOKEN_SAVED_AT_KEY)
                preferences.remove(TOKEN_LAST_VERIFIED_KEY)
                preferences.remove(TOKEN_IS_VALID_KEY)
            }
            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(DomainException.UnknownError("Failed to clear tokens: ${exception.message}"))
        }
    }

    override suspend fun isTokenValid(): Result<Boolean> = withContext(dispatcher) {
        try {
            val preferences = dataStore.data.first()
            val isValid = isTokenStillValid(preferences)

            // Update last verified timestamp
            if (isValid) {
                dataStore.edit { prefs ->
                    prefs[TOKEN_LAST_VERIFIED_KEY] = System.currentTimeMillis()
                }
            }

            Result.success(isValid)
        } catch (exception: Exception) {
            Result.success(false)
        }
    }

    /**
     * Enhanced token validation with multiple checks
     */
    private fun isTokenStillValid(preferences: Preferences): Boolean {
        val accessToken = preferences[ACCESS_TOKEN_KEY]
        val savedAt = preferences[TOKEN_SAVED_AT_KEY] ?: 0L
        val isMarkedValid = preferences[TOKEN_IS_VALID_KEY] ?: false

        if (accessToken.isNullOrEmpty() || !isMarkedValid) {
            return false
        }

        val currentTime = System.currentTimeMillis()
        val tokenAge = currentTime - savedAt
        val maxTokenAge = TOKEN_VALIDITY_HOURS * MILLISECONDS_IN_HOUR

        return tokenAge < maxTokenAge
    }

    /**
     * Reactive token validity observation
     */
    fun observeTokenValidity() = dataStore.data.map { preferences ->
        isTokenStillValid(preferences)
    }

    companion object {
        private val ACCESS_TOKEN_KEY = stringPreferencesKey(AppConstants.ACCESS_TOKEN_KEY)
        private val REFRESH_TOKEN_KEY = stringPreferencesKey(AppConstants.REFRESH_TOKEN_KEY)
        private val TOKEN_SAVED_AT_KEY = longPreferencesKey("token_saved_at")
        private val TOKEN_LAST_VERIFIED_KEY = longPreferencesKey("token_last_verified")
        private val TOKEN_IS_VALID_KEY = booleanPreferencesKey("token_is_valid")

        private const val TOKEN_VALIDITY_HOURS = 24L
        private const val MILLISECONDS_IN_HOUR = 3600000L
    }
}
