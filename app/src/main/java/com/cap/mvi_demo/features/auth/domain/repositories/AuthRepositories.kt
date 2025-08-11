package com.cap.mvi_demo.features.auth.domain.repositories

import com.cap.mvi_demo.features.auth.domain.entities.LoginCredentials
import com.cap.mvi_demo.features.auth.domain.entities.User

/**
 * Authentication repository interface following Clean Architecture principles
 * Defines contract for authentication operations
 */
interface AuthRepository {
    suspend fun login(credentials: LoginCredentials): Result<AuthResult>
    suspend fun register(credentials: LoginCredentials): Result<AuthResult>
    suspend fun logout(): Result<Unit>
    suspend fun refreshToken(): Result<TokenPair>
}

/**
 * User repository interface for user data operations
 */
interface UserRepository {
    suspend fun getCurrentUser(): Result<User?>
    suspend fun saveUser(user: User): Result<Unit>
    suspend fun updateUser(user: User): Result<Unit>
    suspend fun deleteUser(): Result<Unit>
}

/**
 * Token repository interface for secure token management
 */
interface TokenRepository {
    suspend fun saveTokens(accessToken: String, refreshToken: String): Result<Unit>
    suspend fun getAccessToken(): Result<String?>
    suspend fun getRefreshToken(): Result<String?>
    suspend fun clearTokens(): Result<Unit>
    suspend fun isTokenValid(): Result<Boolean>
}

/**
 * Authentication result data class
 */
data class AuthResult(
    val user: User,
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Long
)

/**
 * Token pair data class
 */
data class TokenPair(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Long = 3600L // Default 1 hour expiry
)
