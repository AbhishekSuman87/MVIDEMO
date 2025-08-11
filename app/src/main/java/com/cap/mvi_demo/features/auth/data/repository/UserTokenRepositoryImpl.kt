/**
 * User and Token repository implementations using SharedPreferences
 * Following Clean Architecture data layer patterns
 */
package com.cap.mvi_demo.features.auth.data.repository

import android.content.SharedPreferences
import com.cap.mvi_demo.features.auth.domain.repositories.UserRepository
import com.cap.mvi_demo.features.auth.domain.repositories.TokenRepository
import com.cap.mvi_demo.features.auth.domain.entities.User
import com.cap.mvi_demo.features.auth.domain.entities.AccessToken
import com.cap.mvi_demo.features.auth.domain.entities.RefreshToken
import com.cap.mvi_demo.core.common.AppConstants
import com.cap.mvi_demo.core.domain.exceptions.DomainException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/**
 * User repository implementation using SharedPreferences
 * Handles local user data persistence
 */
@Singleton
class UserRepositoryImpl @Inject constructor(
    private val sharedPreferences: SharedPreferences,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : UserRepository {

    override suspend fun saveUser(user: User): Result<Unit> = withContext(dispatcher) {
        try {
            val userJson = Json.encodeToString(user)
            sharedPreferences.edit()
                .putString(KEY_USER_DATA, userJson)
                .putInt(AppConstants.USER_ID_KEY, user.userId)
                .apply()
            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(DomainException.UnknownError("Failed to save user data"))
        }
    }

    override suspend fun getCurrentUser(): Result<User?> = withContext(dispatcher) {
        try {
            val userJson = sharedPreferences.getString(KEY_USER_DATA, null)
            if (userJson != null) {
                val user = Json.decodeFromString<User>(userJson)
                Result.success(user)
            } else {
                Result.success(null)
            }
        } catch (exception: Exception) {
            Result.failure(DomainException.UnknownError("Failed to retrieve user data"))
        }
    }

    override suspend fun clearUserData(): Result<Unit> = withContext(dispatcher) {
        try {
            sharedPreferences.edit()
                .remove(KEY_USER_DATA)
                .remove(AppConstants.USER_ID_KEY)
                .apply()
            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(DomainException.UnknownError("Failed to clear user data"))
        }
    }

    companion object {
        private const val KEY_USER_DATA = "user_data"
    }
}

/**
 * Token repository implementation using SharedPreferences
 * Handles secure token storage with validation
 */
@Singleton
class TokenRepositoryImpl @Inject constructor(
    private val sharedPreferences: SharedPreferences,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : TokenRepository {

    override suspend fun saveTokens(
        accessToken: AccessToken,
        refreshToken: RefreshToken
    ): Result<Unit> = withContext(dispatcher) {
        try {
            val timestamp = System.currentTimeMillis()
            sharedPreferences.edit()
                .putString(AppConstants.ACCESS_TOKEN_KEY, accessToken.value)
                .putString(AppConstants.REFRESH_TOKEN_KEY, refreshToken.value)
                .putLong(KEY_TOKEN_TIMESTAMP, timestamp)
                .apply()
            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(DomainException.UnknownError("Failed to save tokens"))
        }
    }

    override suspend fun getAccessToken(): Result<AccessToken?> = withContext(dispatcher) {
        try {
            val token = sharedPreferences.getString(AppConstants.ACCESS_TOKEN_KEY, null)
            if (token != null) {
                Result.success(AccessToken(token))
            } else {
                Result.success(null)
            }
        } catch (exception: Exception) {
            Result.failure(DomainException.UnknownError("Failed to retrieve access token"))
        }
    }

    override suspend fun getRefreshToken(): Result<RefreshToken?> = withContext(dispatcher) {
        try {
            val token = sharedPreferences.getString(AppConstants.REFRESH_TOKEN_KEY, null)
            if (token != null) {
                Result.success(RefreshToken(token))
            } else {
                Result.success(null)
            }
        } catch (exception: Exception) {
            Result.failure(DomainException.UnknownError("Failed to retrieve refresh token"))
        }
    }

    override suspend fun clearTokens(): Result<Unit> = withContext(dispatcher) {
        try {
            sharedPreferences.edit()
                .remove(AppConstants.ACCESS_TOKEN_KEY)
                .remove(AppConstants.REFRESH_TOKEN_KEY)
                .remove(KEY_TOKEN_TIMESTAMP)
                .apply()
            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(DomainException.UnknownError("Failed to clear tokens"))
        }
    }

    override suspend fun isTokenValid(): Result<Boolean> = withContext(dispatcher) {
        try {
            val accessToken = sharedPreferences.getString(AppConstants.ACCESS_TOKEN_KEY, null)
            val timestamp = sharedPreferences.getLong(KEY_TOKEN_TIMESTAMP, 0L)

            if (accessToken.isNullOrEmpty() || timestamp == 0L) {
                Result.success(false)
            } else {
                // Simple time-based validation - in production, decode JWT and check expiry
                val currentTime = System.currentTimeMillis()
                val tokenAge = currentTime - timestamp
                val maxTokenAge = TOKEN_VALIDITY_HOURS * MILLISECONDS_IN_HOUR

                Result.success(tokenAge < maxTokenAge)
            }
        } catch (exception: Exception) {
            Result.success(false)
        }
    }

    companion object {
        private const val KEY_TOKEN_TIMESTAMP = "token_timestamp"
        private const val TOKEN_VALIDITY_HOURS = 24L
        private const val MILLISECONDS_IN_HOUR = 3600000L
    }
}
