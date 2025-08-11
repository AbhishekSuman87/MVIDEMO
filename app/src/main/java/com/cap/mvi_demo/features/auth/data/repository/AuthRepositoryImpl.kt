/**
 * Repository implementations following Clean Architecture principles
 * Data layer implements domain contracts with concrete implementations
 */
package com.cap.mvi_demo.features.auth.data.repository

import com.cap.mvi_demo.features.auth.domain.repositories.AuthRepository
import com.cap.mvi_demo.features.auth.domain.repositories.AuthResult
import com.cap.mvi_demo.features.auth.domain.entities.LoginCredentials
import com.cap.mvi_demo.features.auth.domain.entities.RefreshToken
import com.cap.mvi_demo.features.auth.data.api.AuthApiService
import com.cap.mvi_demo.features.auth.data.dto.toDto
import com.cap.mvi_demo.features.auth.data.dto.toDomain
import com.cap.mvi_demo.core.domain.exceptions.DomainException
import com.cap.mvi_demo.core.domain.exceptions.NetworkException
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
            } catch (exception: IOException) {
                Result.failure(DomainException.NetworkError("Network connection failed"))
            } catch (exception: Exception) {
                Result.failure(DomainException.UnknownError(exception.message ?: "Unknown error occurred"))
            }
        }

    override suspend fun refreshToken(refreshToken: RefreshToken): Result<AuthResult> {
        // Implementation for token refresh - placeholder for future enhancement
        return Result.failure(DomainException.UnknownError("Refresh token not implemented"))
    }

    override suspend fun logout(): Result<Unit> {
        // Implementation for logout API call - placeholder for future enhancement
        return Result.success(Unit)
    }

    override suspend fun isUserAuthenticated(): Boolean {
        // Since this is the network repository implementation,
        // we delegate authentication checking to the token and user repositories
        // This method serves as a fallback and typically returns false for network-only checks
        return false
    }

    companion object {
        private const val HTTP_UNAUTHORIZED = 401
        private val HTTP_SERVER_ERROR_RANGE = 500..599
    }
}
