package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 0, // Single user profile
    val name: String = "Campus Miner",
    val tokens: Int = 500, // Starts with 500 Newton Tokens
    val isHireMeActive: Boolean = false,
    val mySkillTitle: String = "Kotlin Developer & UI Architect",
    val mySkillRate: Int = 75,
    val mySkillCategory: String = "Tech",
    val isOfficialIdVerified: Boolean = false,
    val mockLatitude: Double = 26.8467,  // Initial coordinates (e.g. Lucknow, India)
    val mockLongitude: Double = 80.9462,
    val mockSsid: String = "Newton_Cafeteria_Lobby_5G",
    val mockSsidVerified: Boolean = true
)

@Entity(tableName = "hiring_listings")
data class HiringListingEntity(
    @PrimaryKey val studentId: String,
    val name: String,
    val skillTitle: String,
    val category: String, // Tech, Design, Science, Writing, Tutoring
    val ratePerHour: Int, // in Newton Tokens
    val rating: Float,
    val distanceKm: Double, // Distance on the Radar
    val isHireMeActive: Boolean = true,
    val bio: String,
    val avatarEmoji: String,
    val nodeLocationName: String // e.g. "Lucknow Biotech Lab", "AP Engineering Cafe", "Delhi Coding Lounge"
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val messageId: Long = 0,
    val lobbyId: String, // e.g. "up_cafe", "ap_lab", "delhi_coding", "aryan_bot", "sara_bot"
    val senderName: String,
    val senderAvatar: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isFromUser: Boolean = false,
    val isBotMessage: Boolean = false
)
