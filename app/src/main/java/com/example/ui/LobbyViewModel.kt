package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.*

class LobbyViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: LobbyRepository

    // Central user state
    val userProfile: StateFlow<UserProfileEntity?>
    val activeListings: StateFlow<List<HiringListingEntity>>

    // Selected lobby channel
    val selectedLobbyId = MutableStateFlow("global")
    
    // Dynamic messages flow based on selected lobby
    val lobbyMessages: StateFlow<List<MessageEntity>>

    // Interactive UI controls
    val radarRange = MutableStateFlow(25f) // Scanning range in km (from 5 to 15,000)
    val isScanning = MutableStateFlow(false)
    val isBotTyping = MutableStateFlow(false)
    val transactionMessage = MutableStateFlow<String?>(null)
    val appMessage = MutableStateFlow<String?>(null)

    // Predefined campus node hotspots for geofencing with GPS limits
    val campusHotspots = listOf(
        Hotspot("Lucknow Biotech Lab", 26.8467, 80.9462, "Newton_Biotech_Lab_5G", "Lucknow Node (UP)"),
        Hotspot("AP Engineering Cafe", 16.5151, 80.6200, "AP_Research_Cafe_Ext", "Guntur Node (AP)"),
        Hotspot("Delhi Coding Lounge", 28.7041, 77.1025, "Delhi_Hostel_Node_4_Global", "Delhi Node (Delhi)"),
        Hotspot("Stanford Design Node", 37.4275, -122.1697, "Stanford_Exchange_Guest", "Silicon Valley Node (USA)")
    )

    init {
        val database = AppDatabase.getDatabase(application)
        repository = LobbyRepository(database)

        userProfile = repository.userProfileFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )

        activeListings = repository.activeListingsFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

        // Dynamically query messages whenever selected lobby changes
        lobbyMessages = selectedLobbyId.flatMapLatest { lobbyId ->
            repository.getMessagesForLobby(lobbyId)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Seed data
        viewModelScope.launch {
            repository.ensureProfileAndPrepopulate()
            // Reset typing feedback
            isBotTyping.value = false
        }
    }

    /**
     * Switch current geofence room
     */
    fun selectLobby(lobbyId: String) {
        selectedLobbyId.value = lobbyId
    }

    /**
     * Trigger radar sweep animation
     */
    fun triggerRadarScan() {
        viewModelScope.launch {
            isScanning.value = true
            delay(1500) // Aesthetic scanner delay
            isScanning.value = false
        }
    }

    /**
     * Change Mock GPS location to warp user to a specific hotspot
     */
    fun warpToHotspot(hotspot: Hotspot) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfileEntity()
            val updated = current.copy(
                mockLatitude = hotspot.lat,
                mockLongitude = hotspot.lon,
                mockSsid = hotspot.ssid,
                mockSsidVerified = true
            )
            repository.updateProfile(updated)
            appMessage.value = "📍 Warped node to ${hotspot.name}. Network SSID verified!"
        }
    }

    /**
     * Update user details or toggle "Hire Me" status
     */
    fun updateUserProfile(name: String, skillTitle: String, rate: Int, isHireMe: Boolean) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfileEntity()
            val updated = current.copy(
                name = name,
                mySkillTitle = skillTitle,
                mySkillRate = rate,
                isHireMeActive = isHireMe
            )
            repository.updateProfile(updated)
            appMessage.value = "Profile Node updated successfully!"
        }
    }

    /**
     * Set ID verification simulated toggle
     */
    fun verifyOfficialId(isVerified: Boolean) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfileEntity()
            val updated = current.copy(isOfficialIdVerified = isVerified)
            repository.updateProfile(updated)
            appMessage.value = if (isVerified) "✅ Student ID verified on blockchain registry!" else "ID verification unlinked."
        }
    }

    /**
     * Claim token faucet (simulating ecosystem activity)
     */
    fun claimTokenFaucet() {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfileEntity()
            val updated = current.copy(tokens = current.tokens + 100)
            repository.updateProfile(updated)
            appMessage.value = "🪙 Claimed 100 Ecosystem Tokens from Sandbox faucet!"
        }
    }

    /**
     * Geofence Check: Checks distance between user coordinates and target hotspot coordinates.
     * Returns true if within active hotspot range (in km).
     */
    fun isConnectedToHotspot(hotspot: Hotspot): Boolean {
        val user = userProfile.value ?: return false
        val distance = calculateDistanceInKmByCoordinate(user.mockLatitude, user.mockLongitude, hotspot.lat, hotspot.lon)
        return distance <= 0.3 // within 300 meters
    }

    /**
     * Hire another campus micro-freelancer
     */
    fun hireContractor(listing: HiringListingEntity) {
        viewModelScope.launch {
            val user = userProfile.value ?: return@launch
            if (user.tokens < listing.ratePerHour) {
                transactionMessage.value = "⚠️ INSUFFICIENT TOKENS: You need ${listing.ratePerHour} Tokens, but you hold ${user.tokens}."
                return@launch
            }

            // Deduct tokens
            val newBalance = user.tokens - listing.ratePerHour
            repository.updateTokens(newBalance)

            transactionMessage.value = "🎉 Contract signed! Hired ${listing.name} for ${listing.ratePerHour} Newton Tokens."

            // Append contract notification message in local channel
            val lobbyId = when (listing.studentId) {
                "aryan_bot" -> "aryan_bot"
                "sara_bot" -> "sara_bot"
                else -> "global"
            }

            repository.insertMessage(
                MessageEntity(
                    lobbyId = lobbyId,
                    senderName = "Ecosystem Ledger",
                    senderAvatar = "⚖️",
                    text = "💼 Transaction ledger approved: ${user.name} contracted ${listing.name} for ${listing.ratePerHour} Tokens/hr. Funds escrowed.",
                    isBotMessage = true
                )
            )

            // Trigger bot interaction
            if (listing.studentId == "aryan_bot" || listing.studentId == "sara_bot") {
                triggerBotAutoGreeting(listing.studentId, listing.name, listing.ratePerHour)
            }
        }
    }

    private suspend fun triggerBotAutoGreeting(botId: String, botName: String, rate: Int) {
        delay(1200)
        isBotTyping.value = true
        delay(2000)
        isBotTyping.value = false

        val text = when (botId) {
            "aryan_bot" -> "Bhai! Thanks for the contract. Mujhe ${rate} tokens successfully escrow mil gaye hain. Suno, let's start coding your feature. Kya banana hai aaj? Java optimize karein ya dynamic radar component inject karein?"
            "sara_bot" -> "Hey there! Relativity tutoring task accepted! 🌌 I got your ${rate} tokens booking in my node wallet. Super excited to learn with you. Newtonian gravity se basic start karein ya Seedha quantum qubits analyze karein?"
            else -> "Thank you! I received your contract."
        }

        repository.insertMessage(
            MessageEntity(
                lobbyId = botId,
                senderName = botName,
                senderAvatar = if (botId == "aryan_bot") "👨‍💻" else "🛰️",
                text = text,
                isBotMessage = true
            )
        )
    }

    /**
     * Send chat message and trigger bots
     */
    fun sendMessage(lobbyId: String, textContent: String) {
        if (textContent.trim().isEmpty()) return

        viewModelScope.launch {
            val profile = userProfile.value ?: UserProfileEntity()
            val userMsg = MessageEntity(
                lobbyId = lobbyId,
                senderName = profile.name,
                senderAvatar = "🤠",
                text = textContent,
                isFromUser = true
            )
            repository.insertMessage(userMsg)

            // Handle Bot channels
            if (lobbyId == "aryan_bot" || lobbyId == "sara_bot") {
                executeBotWorkflow(lobbyId, textContent)
            } else {
                // In other rooms, simulate a humorous peer response after a few seconds
                simulatePeerChatResponse(lobbyId, textContent)
            }
        }
    }

    private fun simulatePeerChatResponse(lobbyId: String, textContent: String) {
        viewModelScope.launch {
            delay(1500)
            val randomPeers = when(lobbyId) {
                "up_cafe" -> listOf("Priya Deshmukh" to "🎨", "Amit Verma" to "🧬")
                "ap_lab" -> listOf("Sara Iyer" to "🛰️", "Prof. Shridhar" to "🎓")
                "delhi_coding" -> listOf("Aryan Sharma" to "👨‍💻", "Rahul Verma" to "🧠")
                else -> listOf("CampNode Peer" to "🎒")
            }
            val peer = randomPeers.random()
            
            repository.insertMessage(
                MessageEntity(
                    lobbyId = lobbyId,
                    senderName = peer.first,
                    senderAvatar = peer.second,
                    text = "Lobby is alive! I saw your node query. In the final physical sandbox demo, our coordinates will auto-lock. SSID validation looks super clean here.",
                    isBotMessage = true
                )
            )
        }
    }

    private suspend fun executeBotWorkflow(botId: String, textContent: String) {
        isBotTyping.value = true

        val personalityInstruction = when (botId) {
            "aryan_bot" -> """
                You are Aryan Sharma, a 22-year-old Verified Dev Lead and student at DTU, Delhi. You are helpful, highly technical, and represent "Newton's Lobby" developers.
                You speak conversational Hinglish (Hindi + English mix) naturally. Use friendly phrases like "Bhai", "Haan", "Suno", "Bilkul", "Awesome", "Sure", "Karta hoon".
                Your character follows a student scheduler: classes during day, hackathons at night, often busy but always helpful.
                Answer queries regarding coding, building Newton's Lobby, native developer hacks, and decentralized blockchain student tokens.
                Keep responses concise, interactive, under 100-120 words. Do NOT use markdown code blocks or long formatting, keep it chatting simulator styled!
            """.trimIndent()
            else -> """
                You are Sara Iyer, a 20-year-old Quantum Physics and Aerospace tutoring coordinator. You are a super smart junior at AP University.
                You explain physics and maths in highly understandable Hinglish (Hindi + English) with cute examples (e.g., comparing Schrodinger's wave function to a college lecture hall, or gravity to a campus trampoline!).
                You talk informally and enthusiastically, using phrases like "Hey there!", "Arey!", "Suno", "Simple hai", "Cosmic weight", "Exam ready".
                Keep responses concise, energetic, friendly, and educational, under 100-120 words. Do NOT use markdown code blocks, think like you are responding on a college chat app lobby!
            """.trimIndent()
        }

        // Collect message history to pass context (last 5 messages)
        val historyFlow = repository.getMessagesForLobby(botId).firstOrNull() ?: emptyList()
        val historyJson = historyFlow.takeLast(5).map {
            ContentJson(parts = listOf(PartJson(text = "${it.senderName}: ${it.text}")))
        }

        try {
            // Attempt REAL Gemini network call
            val aiResponse = GeminiClient.generateBotResponse(
                prompt = textContent,
                history = historyJson,
                personalityInstruction = personalityInstruction
            )
            
            // Artificial delay to make typing indicators feel realistic
            delay(1200)
            isBotTyping.value = false

            repository.insertMessage(
                MessageEntity(
                    lobbyId = botId,
                    senderName = if (botId == "aryan_bot") "Aryan Sharma" else "Sara Iyer",
                    senderAvatar = if (botId == "aryan_bot") "👨‍💻" else "🛰️",
                    text = aiResponse,
                    isBotMessage = true
                )
            )
        } catch (e: Exception) {
            // Plan B Architecture: Seamless simulated responses offline or on key failure
            delay(2000)
            isBotTyping.value = false

            val fallbackResponse = generatePlanBFallbackResponse(botId, textContent)
            repository.insertMessage(
                MessageEntity(
                    lobbyId = botId,
                    senderName = if (botId == "aryan_bot") "Aryan Sharma (Mock Core)" else "Sara Iyer (Mock Core)",
                    senderAvatar = if (botId == "aryan_bot") "👨‍💻" else "🛰️",
                    text = fallbackResponse,
                    isBotMessage = true
                )
            )
        }
    }

    private fun generatePlanBFallbackResponse(botId: String, userMessage: String): String {
        val query = userMessage.lowercase()
        return if (botId == "aryan_bot") {
            when {
                query.contains("token") || query.contains("paisa") || query.contains("earn") -> 
                    "Suno bhai, token economy simple hai! Users toggle 'Hire Me' to list services, and other nodes hire them. 10% commission ecosystem pool mein jata hai. Aap dynamic balance profile se badha sakte ho testing ke liye!"
                query.contains("code") || query.contains("program") || query.contains("android") -> 
                    "Bhai! Android build works brilliantly on Android 12+ dynamic styling. System design ke rules clear hain: No thread congestion on local DB, and custom Canvas for dynamic tracking rings!"
                query.contains("hey") || query.contains("hello") || query.contains("hi") -> 
                    "Bhai, aagaye! Welcome to our coding lounge. Kya project analyze kar rahe ho? DM me if you need help on our peer sandbox systems."
                else -> 
                    "Bhai, awesome point! Maine system logs checks kiye aur design ekdum clear hai. Aap profile se locations shift karke AP and UP lobbies test out kar sakte ho."
            }
        } else {
            when {
                query.contains("physics") || query.contains("math") || query.contains("relativity") -> 
                    "Arey suno! Simple hai - Einstein Ne bola tha space-time fabric ek rubber sheet jaisa hai, jab major campus nodes (bade masses) uspar baithenge toh curvature double ho jayega! Relativistic speed se exam notes clear karlo."
                query.contains("quantum") || query.contains("schrodinger") -> 
                    "Suno, Schrodinger's Cat wala concept? Jab tak lobby geofence lock kholke chat select nahi karoge, peer active bhi hai aur deactivated bhi! Instant collapse of superposition! Mind-blowing haina?"
                query.contains("hey") || query.contains("hello") || query.contains("hi") -> 
                    "Hey there! 🛰️ Sara here. Physics exam se darr lag raha hai kya? Main Hinglish explanations dekar stress zero kar dungi! Pucho kya solve karu?"
                else -> 
                    "Arey! Cosmic frequency check clear! 🌌 Your signal reached AP node perfectly. Superposition physics queries are my absolute favorite, push standard inputs!"
            }
        }
    }

    /**
     * Clear Chat logs for demo sanitization
     */
    fun clearChatHistory(lobbyId: String) {
        viewModelScope.launch {
            repository.deleteMessagesForLobby(lobbyId)
            repository.insertMessage(
                MessageEntity(
                    lobbyId = lobbyId,
                    senderName = "System Ledger",
                    senderAvatar = "⚙️",
                    text = "Chat history purged. Sandbox room reset completed successfully.",
                    isBotMessage = true
                )
            )
        }
    }

    /**
     * Distance Vector Scaling: Calculate distance between two coordinates in kilometers (Haversine formula)
     */
    fun calculateDistanceInKmByCoordinate(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0 // Earth radius in km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2.0) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2.0)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}

data class Hotspot(
    val name: String,
    val lat: Double,
    val lon: Double,
    val ssid: String,
    val subtitle: String
)
