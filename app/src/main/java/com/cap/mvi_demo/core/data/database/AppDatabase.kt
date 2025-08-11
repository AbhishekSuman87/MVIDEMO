/**
 * Modern Room database implementation replacing traditional SQLite
 * Provides type-safe database access with coroutines support
 */
package com.cap.mvi_demo.core.data.database

import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Dao
import androidx.room.Query
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Delete
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.TypeConverter
import kotlinx.coroutines.flow.Flow
import com.cap.mvi_demo.core.common.AppConstants

/**
 * User entity for Room database
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val userId: Int,
    val roleId: Int,
    val name: String,
    val email: String,
    val points: Int,
    val lastVisit: String,
    val lastScrId: String,
    val subscriber: Int,
    val modules: String,
    val notes: String,
    val surveys: String,
    val hwScore: String,
    val hwPrevScore: String,
    val streak: String,
    val wkDays: String,
    val wkHours: String,
    val isCoach: Boolean,
    val noOfVisits: Int,
    val actKeys: String, // JSON string
    val bkMrkScrs: String, // JSON string
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * User DAO with reactive queries
 */
@Dao
interface UserDao {

    @Query("SELECT * FROM users WHERE userId = :userId")
    suspend fun getUserById(userId: Int): UserEntity?

    @Query("SELECT * FROM users WHERE userId = :userId")
    fun observeUserById(userId: Int): Flow<UserEntity?>

    @Query("SELECT * FROM users LIMIT 1")
    suspend fun getCurrentUser(): UserEntity?

    @Query("SELECT * FROM users LIMIT 1")
    fun observeCurrentUser(): Flow<UserEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Query("DELETE FROM users")
    suspend fun clearAllUsers()

    @Delete
    suspend fun deleteUser(user: UserEntity)
}

/**
 * Type converters for complex data types
 */
class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return value.joinToString(",")
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        return if (value.isEmpty()) emptyList() else value.split(",")
    }
}

/**
 * Main Room database
 */
@Database(
    entities = [UserEntity::class],
    version = AppConstants.DATABASE_VERSION,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
}
