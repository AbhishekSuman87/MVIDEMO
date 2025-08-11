package com.cap.mvi_demo.features.auth.domain.entities

/**
 * User domain entity following Clean Architecture principles
 * Represents a user in the business domain
 */
data class User(
    val id: String,
    val userId: String = id, // Alias for backward compatibility
    val name: String,
    val email: String,
    val roleId: Int = 0,
    val points: Int = 0,
    val lastVisit: String = "",
    val isSubscriber: Boolean = false,
    val profileImageUrl: String? = null,
    val isEmailVerified: Boolean = false,
    val isCoach: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val lastLoginAt: Long? = null
) {
    fun getDisplayName(): String = name.ifBlank { email.substringBefore('@') }

    fun hasProfileImage(): Boolean = !profileImageUrl.isNullOrBlank()

    fun isActive(): Boolean = lastLoginAt != null &&
        (System.currentTimeMillis() - lastLoginAt) < ACTIVE_THRESHOLD_MS

    companion object {
        private const val ACTIVE_THRESHOLD_MS = 30L * 24 * 60 * 60 * 1000 // 30 days

        fun createEmpty(): User = User(
            id = "",
            name = "",
            email = ""
        )
    }
}
