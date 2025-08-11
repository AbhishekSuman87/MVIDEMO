/**
 * Domain layer repository interfaces (contracts)
 * These define the business requirements without implementation details
 */
package com.cap.mvi_demo.features.auth.domain.repositories

import com.cap.mvi_demo.features.auth.domain.entities.LoginCredentials
import com.cap.mvi_demo.features.auth.domain.entities.User
import com.cap.mvi_demo.features.auth.domain.entities.AccessToken
import com.cap.mvi_demo.features.auth.domain.entities.RefreshToken

/**
 * Authentication repository contract following Interface Segregation Principle
 * Separated into reader and writer interfaces for better testability
 */
interface AuthRepository {
    suspend fun login(credentials: LoginCredentials): Result<AuthResult>
    suspend fun refreshToken(refreshToken: RefreshToken): Result<AuthResult>
    suspend fun logout(): Result<Unit>
    suspend fun isUserAuthenticated(): Boolean
}

/**
 * User data repository contract
 */
interface UserRepository {
    suspend fun saveUser(user: User): Result<Unit>
    suspend fun getCurrentUser(): Result<User?>
    suspend fun clearUserData(): Result<Unit>
}

/**
 * Token storage repository contract
 */
interface TokenRepository {
    suspend fun saveTokens(accessToken: AccessToken, refreshToken: RefreshToken): Result<Unit>
    suspend fun getAccessToken(): Result<AccessToken?>
    suspend fun getRefreshToken(): Result<RefreshToken?>
    suspend fun clearTokens(): Result<Unit>
    suspend fun isTokenValid(): Result<Boolean>
}

/**
 * Authentication result containing user and tokens
 */
data class AuthResult(
    val user: User,
    val accessToken: AccessToken,
    val refreshToken: RefreshToken
)
