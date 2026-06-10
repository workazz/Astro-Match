package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey val uid: String,
    val displayName: String,
    val age: Int,
    val birthDate: String, // YYYY-MM-DD
    val gender: String, // "Pria", "Wanita", "Non-binary", "Prefer not to say"
    val interestedIn: String, // "Pria", "Wanita", "Semua"
    val bio: String,
    val avatarId: Int, // Represents which stylized custom celestial avatar to draw (1 to 8)
    val tags: String, // Comma-separated interests (e.g., "Musik,Game,Kopi")
    val distanceKm: Int, // distance in km
    val isMe: Boolean = false,
    val showDistance: Boolean = true,
    val isIncognito: Boolean = false,
    val maxDistance: Int = 50,
    val ageRangeMin: Int = 18,
    val ageRangeMax: Int = 40,
    val isProfileComplete: Boolean = false,
    val isPremium: Boolean = false,
    val lastActive: Long = System.currentTimeMillis()
)

@Entity(tableName = "likes")
data class LikeEntity(
    @PrimaryKey(autoGenerate = true) val likeId: Int = 0,
    val fromUid: String,
    val toUid: String,
    val status: String, // "like", "skip"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "matches")
data class MatchEntity(
    @PrimaryKey val matchId: String, // "user1_user2"
    val user1Id: String,
    val user2Id: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isActive: Boolean = true,
    val lastMessage: String = "",
    val lastMessageTimestamp: Long = 0L
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val messageId: Int = 0,
    val matchId: String,
    val senderId: String,
    val text: String,
    val type: String = "text", // "text", "voice", "image"
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
