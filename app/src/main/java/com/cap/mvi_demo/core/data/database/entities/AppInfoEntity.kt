package com.cap.mvi_demo.core.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Placeholder entity for Room database setup
 * This can be removed once you add actual entities to your database
 */
@Entity(tableName = "app_info")
data class AppInfoEntity(
    @PrimaryKey
    val id: Int = 1,
    val version: String = "1.0.0",
    val lastUpdated: Long = System.currentTimeMillis()
)
