/**
 * Repository implementations following Clean Architecture principles
 * Data layer implements domain contracts with concrete implementations
 */
package com.cap.mvi_demo.features.auth.data.repository

import com.cap.mvi_demo.features.auth.domain.repositories.AuthRepository
import com.cap.mvi_demo.features.auth.domain.repositories.AuthResult
import com.cap.mvi_demo.features.auth.domain.repositories.TokenPair
import com.cap.mvi_demo.features.auth.domain.entities.LoginCredentials
import com.cap.mvi_demo.features.auth.data.api.AuthApiService
import com.cap.mvi_demo.features.auth.data.dto.toDto
import com.cap.mvi_demo.features.auth.data.dto.toDomain
import com.cap.mvi_demo.core.domain.exceptions.DomainException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Authentication repository implementation
 * Handles network communication and error mapping
 */
@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val apiService: AuthApiService,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : AuthRepository {

    override suspend fun login(credentials: LoginCredentials): Result<AuthResult> =
        withContext(dispatcher) {
            try {
                val response = apiService.login(credentials.toDto())

                when {
                    response.isSuccessful -> {
                        val responseBody = response.body()
                        if (responseBody != null) {
                            Result.success(responseBody.toDomain())
                        } else {
                            Result.failure(DomainException.UnknownError("Empty response body"))
                        }
                    }
                    response.code() == HTTP_UNAUTHORIZED -> {
                        Result.failure(DomainException.AuthenticationError("Invalid credentials"))
                    }
                    response.code() in HTTP_SERVER_ERROR_RANGE -> {
                        Result.failure(DomainException.ServerError("Server error: ${response.code()}"))
                    }
                    else -> {
                        Result.failure(DomainException.NetworkError("Network error: ${response.code()}"))
                    }
                }
            } catch (_: IOException) {
                Result.failure(DomainException.NetworkError("Network connection failed"))
            } catch (exception: Exception) {
                Result.failure(DomainException.UnknownError(exception.message ?: "Unknown error occurred"))
            }
        }

    override suspend fun register(credentials: LoginCredentials): Result<AuthResult> =
        withContext(dispatcher) {
            try {
                val response = apiService.register(credentials.toDto())

                when {
                    response.isSuccessful -> {
                        val responseBody = response.body()
                        if (responseBody != null) {
                            Result.success(responseBody.toDomain())
                        } else {
                            Result.failure(DomainException.UnknownError("Empty response body"))
                        }
                    }
                    response.code() == HTTP_CONFLICT -> {
                        Result.failure(DomainException.ValidationError(listOf("User already exists")))
                    }
                    response.code() in HTTP_SERVER_ERROR_RANGE -> {
                        Result.failure(DomainException.ServerError("Server error: ${response.code()}"))
                    }
                    else -> {
                        Result.failure(DomainException.NetworkError("Network error: ${response.code()}"))
                    }
                }
            } catch (_: IOException) {
                Result.failure(DomainException.NetworkError("Network connection failed"))
            } catch (exception: Exception) {
                Result.failure(DomainException.UnknownError(exception.message ?: "Unknown error occurred"))
            }
        }

    override suspend fun refreshToken(): Result<TokenPair> =
        withContext(dispatcher) {
            try {
                // In a real implementation, you would get the current refresh token from secure storage
                val currentRefreshToken = "Bearer current_refresh_token" // Placeholder
                val response = apiService.refreshToken(currentRefreshToken)

                when {
                    response.isSuccessful -> {
                        val responseBody = response.body()
                        if (responseBody != null) {
                            Result.success(responseBody.toDomain())
                        } else {
                            Result.failure(DomainException.UnknownError("Empty response body"))
                        }
                    }
                    response.code() == HTTP_UNAUTHORIZED -> {
                        Result.failure(DomainException.AuthenticationError("Refresh token expired"))
                    }
                    response.code() in HTTP_SERVER_ERROR_RANGE -> {
                        Result.failure(DomainException.ServerError("Server error: ${response.code()}"))
                    }
                    else -> {
                        Result.failure(DomainException.NetworkError("Network error: ${response.code()}"))
                    }
                }
            } catch (_: IOException) {
                Result.failure(DomainException.NetworkError("Network connection failed"))
            } catch (exception: Exception) {
                Result.failure(DomainException.UnknownError(exception.message ?: "Unknown error occurred"))
            }
        }

    override suspend fun logout(): Result<Unit> =
        withContext(dispatcher) {
            try {
                // In a real implementation, you would get the current access token from secure storage
                val currentAccessToken = "Bearer current_access_token" // Placeholder
                val response = apiService.logout(currentAccessToken)

                when {
                    response.isSuccessful -> {
                        Result.success(Unit)
                    }
                    response.code() in HTTP_SERVER_ERROR_RANGE -> {
                        Result.failure(DomainException.ServerError("Server error: ${response.code()}"))
                    }
                    else -> {
                        Result.failure(DomainException.NetworkError("Network error: ${response.code()}"))
                    }
                }
            } catch (_: IOException) {
                Result.failure(DomainException.NetworkError("Network connection failed"))
            } catch (exception: Exception) {
                Result.failure(DomainException.UnknownError(exception.message ?: "Unknown error occurred"))
            }
        }

    companion object {
        private const val HTTP_UNAUTHORIZED = 401
        private const val HTTP_CONFLICT = 409
        private val HTTP_SERVER_ERROR_RANGE = 500..599
    }
}
