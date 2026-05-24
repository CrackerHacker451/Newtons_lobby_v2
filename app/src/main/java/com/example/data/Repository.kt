package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class LobbyRepository(private val database: AppDatabase) {
    private val userProfileDao = database.userProfileDao()
    private val hiringListingsDao = database.hiringListingsDao()
    private val messageDao = database.messageDao()

    val userProfileFlow: Flow<UserProfileEntity?> = userProfileDao.getUserProfileFlow()
    val activeListingsFlow: Flow<List<HiringListingEntity>> = hiringListingsDao.getAllActiveListings()

    suspend fun getUserProfile(): UserProfileEntity? {
        return userProfileDao.getUserProfile()
    }

    suspend fun ensureProfileAndPrepopulate() {
        // Ensure a user profile exists
        val currentProfile = userProfileDao.getUserProfile()
        if (currentProfile == null) {
            userProfileDao.insertProfile(UserProfileEntity())
        }

        // Check if hiring listings are empty
        val existingListings = hiringListingsDao.getAllActiveListings().firstOrNull()
        if (existingListings.isNullOrEmpty()) {
            val defaultListings = listOf(
                HiringListingEntity(
                    studentId = "aryan_bot",
                    name = "Aryan Sharma",
                    skillTitle = "Android & AI System Architect",
                    category = "Tech",
                    ratePerHour = 60,
                    rating = 4.9f,
                    distanceKm = 1.2,
                    bio = "Verified Dev Lead. Expert in high-performance native apps, custom canvas animations, and server-side LLMs.",
                    avatarEmoji = "👨‍💻",
                    nodeLocationName = "Delhi Coding Lounge"
                ),
                HiringListingEntity(
                    studentId = "sara_bot",
                    name = "Sara Iyer",
                    skillTitle = "Quantum Physics & Relativity Tutor",
                    category = "Science",
                    ratePerHour = 45,
                    rating = 5.0f,
                    distanceKm = 2.4,
                    bio = "Explaining complex Einstein/Schrodinger mechanics in Hinglish for last-moment exam preps. Aerospace major.",
                    avatarEmoji = "🛰️",
                    nodeLocationName = "AP Engineering Cafe"
                ),
                HiringListingEntity(
                    studentId = "priya_figma",
                    name = "Priya Deshmukh",
                    skillTitle = "Figma UI/UX & Glassmorphism Creator",
                    category = "Design",
                    ratePerHour = 40,
                    rating = 4.8f,
                    distanceKm = 0.8,
                    bio = "Creating clean cyber-brutalist and dark-neon design systems for futuristic Web3 and mobile startups.",
                    avatarEmoji = "🎨",
                    nodeLocationName = "Lucknow Biotech Lab"
                ),
                HiringListingEntity(
                    studentId = "rahul_dsa",
                    name = "Rahul Verma",
                    skillTitle = "DSA Interview Prep & Python Coach",
                    category = "Tutoring",
                    ratePerHour = 50,
                    rating = 4.7f,
                    distanceKm = 12.5,
                    bio = "Competitive coder. Let's whiteboard recursive trees, dp arrays, and solve LeetCode problems together.",
                    avatarEmoji = "🧠",
                    nodeLocationName = "Delhi Coding Lounge"
                ),
                HiringListingEntity(
                    studentId = "alex_ethics",
                    name = "Alex Mercer",
                    skillTitle = "Tech Ethics & Pitch-Deck Coach",
                    category = "Writing",
                    ratePerHour = 55,
                    rating = 4.6f,
                    distanceKm = 11450.0,
                    bio = "Stanford exchange student. Hit me up for pitch-deck feedbacks, venture logic, and philosophical debates on human capital.",
                    avatarEmoji = "🏛️",
                    nodeLocationName = "Stanford Design Node"
                ),
                HiringListingEntity(
                    studentId = "prof_shridhar",
                    name = "Prof. Shridhar",
                    skillTitle = "Distributed Systems & Smart Contract advisor",
                    category = "Tech",
                    ratePerHour = 90,
                    rating = 4.95f,
                    distanceKm = 2.4,
                    bio = "Visiting scholar teaching micro-economies and peer-to-peer student networks globally.",
                    avatarEmoji = "🎓",
                    nodeLocationName = "AP Engineering Cafe"
                )
            )
            hiringListingsDao.insertAllListings(defaultListings)
        }

        // Welcome chats prepopulate if empty
        val globalMsgs = messageDao.getMessagesForLobby("global").firstOrNull()
        if (globalMsgs.isNullOrEmpty()) {
            messageDao.insertMessage(
                MessageEntity(
                    lobbyId = "global",
                    senderName = "System Agent",
                    senderAvatar = "🤖",
                    text = "Welcome to Newton's Lobby! Change your location to unlock geofenced local chats, search real-time student nodes on the Radar, or earn tokens in the Freelance board.",
                    isBotMessage = true
                )
            )
        }
    }

    suspend fun updateProfile(profile: UserProfileEntity) {
        userProfileDao.updateProfile(profile)
    }

    suspend fun updateTokens(newBalance: Int) {
        userProfileDao.updateTokens(newBalance)
    }

    fun getMessagesForLobby(lobbyId: String): Flow<List<MessageEntity>> {
        return messageDao.getMessagesForLobby(lobbyId)
    }

    suspend fun insertMessage(message: MessageEntity) {
        messageDao.insertMessage(message)
    }

    suspend fun deleteMessagesForLobby(lobbyId: String) {
        messageDao.deleteMessagesForLobby(lobbyId)
    }

    suspend fun updateActiveStatus(studentId: String, active: Boolean) {
        hiringListingsDao.updateActiveStatus(studentId, active)
    }
}
