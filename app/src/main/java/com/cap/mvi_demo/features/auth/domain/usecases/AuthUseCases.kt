/**
 * Complete authentication use cases implementing business logic
 * Updated with modern DataStore and latest architectural patterns
 */
package com.cap.mvi_demo.features.auth.domain.usecases

import com.cap.mvi_demo.core.domain.usecases.UseCase
import com.cap.mvi_demo.core.domain.usecases.NoInputUseCase
import com.cap.mvi_demo.features.auth.domain.entities.LoginCredentials
import com.cap.mvi_demo.features.auth.domain.entities.User
import com.cap.mvi_demo.features.auth.domain.repositories.AuthRepository
import com.cap.mvi_demo.features.auth.domain.repositories.UserRepository
import com.cap.mvi_demo.features.auth.domain.repositories.TokenRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * Primary login use case with enhanced flow control
 * Orchestrates complete authentication process with proper error handling
 */
class LoginUserUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val tokenRepository: TokenRepository
) : UseCase<LoginUserUseCase.Params, Flow<LoginResult>> {

    override suspend fun execute(input: Params): Result<Flow<LoginResult>> {
        return Result.success(
            flow {
                emit(LoginResult.Loading)

                try {
                    // Perform login API call
                    authRepository.login(input.credentials)
                        .onSuccess { authResult ->
                            // Save tokens securely
                            tokenRepository.saveTokens(
                                authResult.accessToken,
                                authResult.refreshToken
                            ).getOrThrow()

                            // Save user data
                            userRepository.saveUser(authResult.user).getOrThrow()

                            emit(LoginResult.Success(authResult.user))
                        }
                        .onFailure { exception ->
                            emit(LoginResult.Error(exception))
                        }
                } catch (exception: Exception) {
                    emit(LoginResult.Error(exception))
                }
            }
        )
    }

    data class Params(val credentials: LoginCredentials)
}

/**
 * Enhanced result wrapper for login operations
 */
sealed interface LoginResult {
    object Loading : LoginResult
    data class Success(val user: User) : LoginResult
    data class Error(val exception: Throwable) : LoginResult
}

/**
 * Use case for getting current user with reactive updates
 */
class GetCurrentUserUseCase @Inject constructor(
    private val userRepository: UserRepository
) : NoInputUseCase<User?> {

    override suspend fun execute(): Result<User?> {
        return userRepository.getCurrentUser()
    }
}

/**
 * Enhanced authentication check with token validation
 */
class IsUserAuthenticatedUseCase @Inject constructor(
    private val tokenRepository: TokenRepository,
    private val userRepository: UserRepository
) : NoInputUseCase<Boolean> {

    override suspend fun execute(): Result<Boolean> {
        return try {
            val hasValidToken = tokenRepository.isTokenValid().getOrElse { false }
            val hasUser = userRepository.getCurrentUser().getOrNull() != null
            Result.success(hasValidToken && hasUser)
        } catch (exception: Exception) {
            Result.success(false)
        }
    }
}

/**
 * Comprehensive logout with cleanup
 */
class LogoutUserUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val tokenRepository: TokenRepository
) : NoInputUseCase<Unit> {

    override suspend fun execute(): Result<Unit> {
        return try {
            // Attempt server logout (non-blocking)
            authRepository.logout().getOrNull()

            // Clear local data (always succeeds)
            tokenRepository.clearTokens().getOrThrow()
            userRepository.clearUserData().getOrThrow()

            Result.success(Unit)
        } catch (exception: Exception) {
            // Even if local cleanup fails, ensure tokens are cleared
            tokenRepository.clearTokens()
            userRepository.clearUserData()
            Result.success(Unit)
        }
    }
}
