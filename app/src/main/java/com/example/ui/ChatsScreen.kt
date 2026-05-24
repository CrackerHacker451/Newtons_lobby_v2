package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MessageEntity
import com.example.data.UserProfileEntity
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatsScreen(
    viewModel: LobbyViewModel,
    modifier: Modifier = Modifier
) {
    val messages by viewModel.lobbyMessages.collectAsState()
    val selectedLobbyId by viewModel.selectedLobbyId.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val isBotTyping by viewModel.isBotTyping.collectAsState()

    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var typedText by remember { mutableStateOf("") }

    // Scroll to bottom when new messages arrive
    LaunchedEffect(messages.size, isBotTyping) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    // List of channel tabs
    val lobbyTabs = listOf(
        LobbyTabItem("global", "🌍 Global Lobby", "All University Nodes", isHotspot = false),
        LobbyTabItem("aryan_bot", "👨‍💻 Aryan Sharma", "Verified Lead Dev [AI]", isHotspot = false),
        LobbyTabItem("sara_bot", "🛰️ Sara Iyer", "Physics Mentor [AI]", isHotspot = false),
        LobbyTabItem("up_cafe", "🏫 UP Biotech Lab", "Lucknow Campus", isHotspot = true, lat = 26.8467, lon = 80.9462, ssid = "Newton_Biotech_Lab_5G"),
        LobbyTabItem("ap_lab", "🏫 AP Research Cafe", "Guntur AP Campus", isHotspot = true, lat = 16.5151, lon = 80.6200, ssid = "AP_Research_Cafe_Ext"),
        LobbyTabItem("delhi_coding", "🏫 Delhi Coding Hub", "DTU Campus", isHotspot = true, lat = 28.7041, lon = 77.1025, ssid = "Delhi_Hostel_Node_4_Global")
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ElegantBackground)
    ) {
        // Horizontal Channels Bar selector
        Text(
            text = "SELECT CHATROOM NODE",
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = ElegantCyan,
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp),
            letterSpacing = 1.5.sp
        )

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(lobbyTabs) { tab ->
                val isSelected = selectedLobbyId == tab.id
                val user = userProfile ?: UserProfileEntity()

                // Check lock status for local geofenced lobby hotspots
                val isUnlocked = !tab.isHotspot || run {
                    val distance = viewModel.calculateDistanceInKmByCoordinate(user.mockLatitude, user.mockLongitude, tab.lat, tab.lon)
                    distance <= 0.3
                }

                Surface(
                    onClick = { viewModel.selectLobby(tab.id) },
                    color = if (isSelected) ElegantCardBackground else ElegantBackground,
                    border = BorderStroke(
                        width = 1.dp,
                        color = when {
                            isSelected -> ElegantCyan
                            !isUnlocked -> Color(0xFFEF4444).copy(alpha = 0.5f)
                            else -> ElegantBorder
                        }
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("chat_tab_selector_${tab.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tab.label,
                            color = if (isSelected) Color.White else Color.LightGray,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 12.sp
                        )
                        if (!isUnlocked) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Locked Lobby",
                                tint = Color(0xFFEF4444),
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }
        }

        Divider(color = ElegantBorder)

        // Access Verification Boundary checking
        val currentTab = lobbyTabs.first { it.id == selectedLobbyId }
        val user = userProfile ?: UserProfileEntity()
        val isCurrentUnlocked = !currentTab.isHotspot || run {
            val dist = viewModel.calculateDistanceInKmByCoordinate(user.mockLatitude, user.mockLongitude, currentTab.lat, currentTab.lon)
            dist <= 0.3
        }

        if (!isCurrentUnlocked) {
            // SHOW THE SCI-FI GEOFENCE ACCESS LOCKED SCREEN
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(24.dp)
                    .testTag("geofence_lock_panel"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF7F1D1D)) // Blood Red
                        .border(2.dp, Color(0xFFEF4444), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Geofence Lock Icon",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "GEOFENCED RESTRICTION LOBBY",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFEF4444),
                    letterSpacing = 1.sp
                )

                Text(
                    text = "Insiders Only Verification Failed",
                    fontSize = 13.sp,
                    color = Color.LightGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 2.dp)
                )

                Spacer(modifier = Modifier.height(18.dp))

                // GPS & SSID Metrics Dashboard
                Card(
                    colors = CardDefaults.cardColors(containerColor = ElegantCardBackground),
                    border = BorderStroke(1.dp, Color(0xFFFF2E2E).copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("CURRENT GPS NODE:", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Text(
                                "(${user.mockLatitude.toString().take(7)}° N, ${user.mockLongitude.toString().take(7)}° E)",
                                fontSize = 11.sp,
                                color = Color.White,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("LOBBY HOTSPOT GPS:", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Text(
                                "(${currentTab.lat.toString().take(7)}° N, ${currentTab.lon.toString().take(7)}° E)",
                                fontSize = 11.sp,
                                color = ElegantCyan,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("PHYSICAL DISTANCE:", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            val dist = viewModel.calculateDistanceInKmByCoordinate(user.mockLatitude, user.mockLongitude, currentTab.lat, currentTab.lon)
                            Text(
                                "${"%,.1f".format(dist)} KM (Needs < 0.3 KM)",
                                fontSize = 11.sp,
                                color = Color(0xFFEF4444),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("GEOFENCE WiFi SSID:", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Text(
                                currentTab.ssid,
                                fontSize = 11.sp,
                                color = ElegantCyan,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Hinglish: Ye geofenced lobbies spam aur trolls hatane ke liye banayi gayi hain. Aap physically wahan nahi hain, isliye node block kiya gaya hai.",
                    fontSize = 11.sp,
                    color = Color.LightGray,
                    textAlign = TextAlign.Center,
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // GPS Simulator Bypass Button
                Button(
                    onClick = {
                        viewModel.warpToHotspot(
                            Hotspot(currentTab.id, currentTab.lat, currentTab.lon, currentTab.ssid, currentTab.label)
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("warp_bypass_button")
                ) {
                    Icon(imageVector = Icons.Default.ShareLocation, contentDescription = "Simulate", tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Warp Node to ${currentTab.label.split(" ").last()}",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        } else {
            // UNLOCKED ACTIVE CHATROOM VIEW
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("active_chatroom_panel")
            ) {
                // Chatroom Info Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ElegantCardBackground.copy(alpha = 0.5f))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(ElegantCyan)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = currentTab.label,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 13.sp
                            )
                        }
                        Text(
                            text = if (currentTab.isHotspot) "SSID \"${currentTab.ssid}\" Verified Node • High Trust" else "Global Open peer Node",
                            fontSize = 10.sp,
                            color = Color.LightGray
                        )
                    }

                    // Reset Logs link button
                    IconButton(
                        onClick = { viewModel.clearChatHistory(selectedLobbyId) },
                        modifier = Modifier.testTag("purge_chat_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Format Ledger",
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Chat Messages Scroll List
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("chatroom_scroller"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages) { msg ->
                        MessageBubble(msg)
                    }

                    // Bouncing Bot Chatbot Typing Indicator representation
                    if (isBotTyping) {
                        item {
                            BotTypingIndicatorRow(currentTab.label)
                        }
                    }
                }

                Divider(color = ElegantBorder)

                // Chat Typing Box
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ElegantBackground)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = typedText,
                        onValueChange = { typedText = it },
                        placeholder = { Text("Compile message to lobby...", color = Color.Gray, fontSize = 13.sp) },
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = ElegantCardBackground,
                            unfocusedContainerColor = ElegantCardBackground,
                            focusedIndicatorColor = ElegantCyan,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_input_text_field"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            if (typedText.trim().isNotEmpty()) {
                                viewModel.sendMessage(selectedLobbyId, typedText)
                                typedText = ""
                            }
                        },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = ElegantCyan),
                        modifier = Modifier
                            .size(46.dp)
                            .testTag("chat_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Send",
                            tint = ElegantBackground,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MessageBubble(msg: MessageEntity) {
    val alignRight = msg.isFromUser
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (alignRight) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!alignRight) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(ElegantCardBackground),
                contentAlignment = Alignment.Center
            ) {
                Text(msg.senderAvatar, fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Surface(
            color = if (alignRight) ElegantCyanDim else ElegantCardBackground,
            shape = RoundedCornerShape(
                topStart = 14.dp,
                topEnd = 14.dp,
                bottomStart = if (alignRight) 14.dp else 2.dp,
                bottomEnd = if (alignRight) 2.dp else 14.dp
            ),
            border = BorderStroke(1.dp, if (alignRight) ElegantCyan else ElegantBorder),
            modifier = Modifier.widthIn(max = 260.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                if (!alignRight) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = msg.senderName,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 11.sp
                        )
                        if (msg.lobbyId.contains("bot")) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "⚡NODE",
                                color = ElegantCyan,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                }

                Text(
                    text = msg.text,
                    color = Color.White,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        }

        if (alignRight) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(ElegantCyanDim),
                contentAlignment = Alignment.Center
            ) {
                Text(msg.senderAvatar, fontSize = 18.sp)
            }
        }
    }
}

@Composable
fun BotTypingIndicatorRow(currentBotName: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(ElegantCardBackground),
            contentAlignment = Alignment.Center
        ) {
            Text(if (currentBotName.contains("Sara")) "🛰️" else "👨‍💻", fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.width(8.dp))

        Surface(
            color = ElegantCardBackground,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, ElegantBorder),
            modifier = Modifier.widthIn(max = 200.dp)
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Connecting neural core...",
                    color = ElegantCyan,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(end = 4.dp)
                )
                // Simulated pulsing dots or text
            }
        }
    }
}

data class LobbyTabItem(
    val id: String,
    val label: String,
    val subtitle: String,
    val isHotspot: Boolean,
    val lat: Double = 0.0,
    val lon: Double = 0.0,
    val ssid: String = ""
)
