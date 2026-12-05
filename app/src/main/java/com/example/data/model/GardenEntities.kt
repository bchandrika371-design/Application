package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val handle: String,
    val city: String,
    val bio: String,
    val avatarColorHex: Long,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_plants")
data class UserPlantEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ownerId: String,
    val catalogId: Int,
    val nickname: String,
    val commonName: String,
    val hindiName: String,
    val botanicalName: String,
    val category: String,
    val wateringIntervalDays: Int,
    val lastWateredEpochDay: Long,
    val isOutdoor: Boolean,
    val soilMix: String,
    val fertilizerSchedule: String,
    val photoUri: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "watering_logs")
data class WateringLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ownerId: String,
    val plantId: Int,
    val plantName: String,
    val epochDay: Long,
    val status: String, // "WATERED", "RAIN_SKIPPED", "FERTILIZED"
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "growth_logs")
data class GrowthLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ownerId: String,
    val plantId: Int,
    val dateEpochDay: Long,
    val heightCm: Float,
    val leafCount: Int,
    val healthStatus: String, // "Thriving", "Blooming", "New Sprouts", "Needs Care"
    val notes: String,
    val photoUri: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "community_posts")
data class CommunityPostEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val authorId: String,
    val authorName: String,
    val authorHandle: String,
    val authorCity: String,
    val caption: String,
    val plantTag: String,
    val careTip: String,
    val videoUri: String? = null,
    val isSampleReel: Boolean = false,
    val likesCount: Int = 0,
    val repostsCount: Int = 0,
    val commentsCount: Int = 0,
    val isLikedByMe: Boolean = false,
    val isRepostedByMe: Boolean = false,
    val repostedByName: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "post_comments")
data class PostCommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val postId: Int,
    val authorName: String,
    val authorHandle: String,
    val commentText: String,
    val createdAt: Long = System.currentTimeMillis()
)
