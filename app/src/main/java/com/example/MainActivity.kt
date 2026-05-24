package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.*
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme(darkTheme = true, dynamicColor = false) {
                // Main container with full bleeds
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ElegantBackground // Elegant Dark background
                ) {
                    NewtonLobbyAppShell()
                }
            }
        }
    }
}

@Composable
fun NewtonLobbyAppShell() {
    val viewModel: LobbyViewModel = viewModel()
    var selectedTab by remember { mutableStateOf(0) }

    val appMsg by viewModel.appMessage.collectAsState()
    val txMsg by viewModel.transactionMessage.collectAsState()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(ElegantBackground),
        bottomBar = {
            NavigationBar(
                containerColor = ElegantCardBackground,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .border(BorderStroke(1.dp, ElegantBorder), RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .testTag("app_navigation_bar")
            ) {
                // Tab 0: Radar Sweep
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(imageVector = Icons.Default.Radar, contentDescription = "Radar") },
                    label = { Text("Radar", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ElegantCyan,
                        selectedTextColor = ElegantCyan,
                        indicatorColor = ElegantCyan.copy(alpha = 0.15f),
                        unselectedIconColor = ElegantTextDim,
                        unselectedTextColor = ElegantTextDim
                    ),
                    modifier = Modifier.testTag("nav_tab_radar")
                )

                // Tab 1: Hire Gig Economy Board
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(imageVector = Icons.Default.WorkOutline, contentDescription = "Hiring Board") },
                    label = { Text("Economy", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ElegantCyan,
                        selectedTextColor = ElegantCyan,
                        indicatorColor = ElegantCyan.copy(alpha = 0.15f),
                        unselectedIconColor = ElegantTextDim,
                        unselectedTextColor = ElegantTextDim
                    ),
                    modifier = Modifier.testTag("nav_tab_economy")
                )

                // Tab 2: Geofenced Lobbies & DM Chats
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(imageVector = Icons.Default.Forum, contentDescription = "Chats") },
                    label = { Text("Lobbies", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ElegantCyan,
                        selectedTextColor = ElegantCyan,
                        indicatorColor = ElegantCyan.copy(alpha = 0.15f),
                        unselectedIconColor = ElegantTextDim,
                        unselectedTextColor = ElegantTextDim
                    ),
                    modifier = Modifier.testTag("nav_tab_chats")
                )

                // Tab 3: Decentralized Node Passport & Settings Profile
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(imageVector = Icons.Default.QrCodeScanner, contentDescription = "Node Profile") },
                    label = { Text("My Node", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ElegantCyan,
                        selectedTextColor = ElegantCyan,
                        indicatorColor = ElegantCyan.copy(alpha = 0.15f),
                        unselectedIconColor = ElegantTextDim,
                        unselectedTextColor = ElegantTextDim
                    ),
                    modifier = Modifier.testTag("nav_tab_profile")
                )
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Render active screen based on selectedTab
            when (selectedTab) {
                0 -> RadarScreen(
                    viewModel = viewModel,
                    onNavigateToChat = { botId ->
                        viewModel.selectLobby(botId)
                        selectedTab = 2 // Warps to Lobbies Chat tab
                    }
                )
                1 -> HiringBoardScreen(
                    viewModel = viewModel,
                    onNavigateToChat = { botId ->
                        viewModel.selectLobby(botId)
                        selectedTab = 2 // Warps to lobbies Chat tab
                    }
                )
                2 -> ChatsScreen(viewModel = viewModel)
                3 -> ProfileScreen(viewModel = viewModel)
            }

            // EXQUISITE FLOATING TOP GLASSMORPHIC NOTIFICATION HUD
            if (appMsg != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .align(Alignment.TopCenter)
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ElegantCardBackground),
                        border = BorderStroke(1.dp, ElegantCyan),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.appMessage.value = null }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.Info, contentDescription = "Alert", tint = ElegantCyan)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = appMsg!!,
                                color = Color.White,
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = ElegantTextDim, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                // Automatically dismiss alert message after 3.5 seconds
                LaunchedEffect(appMsg) {
                    kotlinx.coroutines.delay(3500)
                    viewModel.appMessage.value = null
                }
            }

            // TRANSACTION RECEIPT MODAL OVERLAY
            if (txMsg != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .align(Alignment.Center)
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ElegantCardBackground),
                        border = BorderStroke(2.dp, ElegantBlue),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.transactionMessage.value = null }
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(ElegantCyanDark, ElegantBackground)
                                    )
                                )
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(ElegantCyanDark),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountBalanceWallet,
                                    contentDescription = "Wallet transaction approved",
                                    tint = ElegantCyan,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "NEWTON LEDGER TRANSACTION APPROVED",
                                fontWeight = FontWeight.Bold,
                                color = ElegantCyan,
                                fontSize = 11.sp,
                                letterSpacing = 1.5.sp
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = txMsg!!,
                                color = Color.White,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = { viewModel.transactionMessage.value = null },
                                colors = ButtonDefaults.buttonColors(containerColor = ElegantCyan),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("Acknowledge Ledger", color = ElegantBackground, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }
                // Automatically dismiss transaction alerts after 4.5 seconds
                LaunchedEffect(txMsg) {
                    kotlinx.coroutines.delay(4500)
                    viewModel.transactionMessage.value = null
                }
            }
        }
    }
}
