package com.cap.mvi_demo.features.auth.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * User entity for Room database following Clean Architecture + MVI principles
 * Self-contained entity without external module dependencies
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: String,
    val email: String,
    val username: String,
    val firstName: String?,
    val lastName: String?,
    val profileImageUrl: String?,
    val isVerified: Boolean = false,
    val isActive: Boolean = true,
    val createdAt: Date,
    val updatedAt: Date
)
