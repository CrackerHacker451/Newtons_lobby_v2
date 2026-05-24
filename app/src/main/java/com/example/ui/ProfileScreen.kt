package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.UserProfileEntity
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: LobbyViewModel,
    modifier: Modifier = Modifier
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ElegantBackground)
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // High-Tech Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "STUDENT passport node",
                    style = MaterialTheme.typography.titleMedium,
                    color = ElegantCyan,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "Decentralized Campus Identity Card",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.LightGray
                )
            }

            // Status Beacon
            Badge(
                containerColor = ElegantCyan,
                contentColor = ElegantBackground,
                modifier = Modifier.testTag("profile_active_beacon")
            ) {
                Text("NODE ALIVE", fontWeight = FontWeight.Bold, modifier = Modifier.padding(2.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // HIGH-TECH PASSPORT / BLOCKCHAIN ID IDENTITY CARD
        userProfile?.let { profile ->
            Card(
                colors = CardDefaults.cardColors(containerColor = ElegantCardBackground),
                border = BorderStroke(1.dp, ElegantBorder),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("blockchain_id_card")
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                colors = listOf(ElegantCardBackground, ElegantBackground)
                            )
                        )
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text(
                                text = "GLOBAL CAMPUS OS IDENTITY",
                                fontSize = 9.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 2.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = profile.name,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 20.sp
                            )
                        }

                        // Verify Status Stamp Badging
                        if (profile.isOfficialIdVerified) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ElegantCyanDim)
                                    .border(1.dp, ElegantCyan, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "✓ SECURE VERIFIED",
                                    color = ElegantCyan,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF7F1D1D))
                                    .border(1.dp, Color(0xFFEF4444), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "⚠ UNVERIFIED NODE",
                                    color = Color(0xFFFCA5A5),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Node Parameters block
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("SANDBOX WALLET", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                            Text("🪙 ${profile.tokens} \$LOBBY Tokens", fontWeight = FontWeight.Bold, color = ElegantCyan, fontSize = 14.sp)
                        }
                        Column(modifier = Modifier.weight(1.1f)) {
                            Text("CURRENT MAC GEOLOC", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                            Text(profile.mockSsid, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp, maxLines = 1)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("BLOCKCHAIN REGISTRY", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                            Text("NODE-003884-VX", fontFamily = FontFamily.Monospace, color = Color.LightGray, fontSize = 11.sp)
                        }
                        Column(modifier = Modifier.weight(1.1f)) {
                            Text("COORDINATES", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                            Text("${profile.mockLatitude.toString().take(6)}° N, ${profile.mockLongitude.toString().take(6)}° E", fontFamily = FontFamily.Monospace, color = Color.LightGray, fontSize = 11.sp)
                        }
                    }

                    Divider(color = ElegantBorder, modifier = Modifier.padding(vertical = 12.dp))

                    // Link Identity Simulation Action
                    if (!profile.isOfficialIdVerified) {
                        Button(
                            onClick = { viewModel.verifyOfficialId(true) },
                            colors = ButtonDefaults.buttonColors(containerColor = ElegantCyan),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("verify_id_button")
                        ) {
                            Icon(imageVector = Icons.Default.VerifiedUser, contentDescription = "Verify", tint = ElegantBackground)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Simulate University Admin Identity Verification", color = ElegantBackground, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { viewModel.verifyOfficialId(false) },
                            border = BorderStroke(1.dp, Color(0xFFEF4444)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("unlink_id_button")
                        ) {
                            Icon(imageVector = Icons.Default.NoEncryption, contentDescription = "Unlink", tint = Color(0xFFEF4444))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Unlink Official Admin Registry", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // COIN FAUCET UNIT
        Card(
            colors = CardDefaults.cardColors(containerColor = ElegantCardBackground),
            border = BorderStroke(1.dp, ElegantBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .padding(14.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TESTING TOKEN FAUCET",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ElegantCyan
                    )
                    Text(
                        text = "Need microtokens to hire Aryan or Sara?",
                        fontSize = 11.sp,
                        color = ElegantTextDim
                    )
                }
                Button(
                    onClick = { viewModel.claimTokenFaucet() },
                    colors = ButtonDefaults.buttonColors(containerColor = ElegantCyan),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("claim_faucet_button")
                ) {
                    Text("+ 🪙 100", color = ElegantBackground, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // DYNAMIC SANDBOX WARP HOTSPOTS LIST
        Text(
            text = "GPS NODE COORDINATES SIMULATOR",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = ElegantCyan,
            modifier = Modifier.padding(bottom = 6.dp),
            letterSpacing = 1.5.sp
        )

        viewModel.campusHotspots.forEach { hotspot ->
            val isCurrentLoc = viewModel.isConnectedToHotspot(hotspot)
            Card(
                colors = CardDefaults.cardColors(containerColor = if (isCurrentLoc) ElegantCyanDim else ElegantCardBackground),
                border = BorderStroke(1.dp, if (isCurrentLoc) ElegantCyan else ElegantBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .clickable { viewModel.warpToHotspot(hotspot) }
                    .testTag("warp_hotspot_item_${hotspot.name.replace(" ", "_")}")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isCurrentLoc) Icons.Default.MyLocation else Icons.Default.LocationOn,
                            contentDescription = "Pin",
                            tint = if (isCurrentLoc) ElegantCyan else ElegantTextDim
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = hotspot.name,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "${hotspot.subtitle} • SSID: ${hotspot.ssid}",
                                fontSize = 11.sp,
                                color = ElegantTextDim
                            )
                        }
                    }

                    if (isCurrentLoc) {
                        Text(
                            text = "CONNECTED",
                            color = ElegantCyan,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    } else {
                        Text(
                            text = "WARP TO",
                            color = ElegantTextDim,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // SAAS DASHBOARD CAMPUS HEATMAP METRICS
        Text(
            text = "CAMPUS CAPACITY HEATMAPS (ADMIN SAAS)",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = ElegantCyan,
            modifier = Modifier.padding(bottom = 6.dp),
            letterSpacing = 1.sp
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = ElegantCardBackground),
            border = BorderStroke(1.dp, ElegantBorder),
            modifier = Modifier.fillMaxWidth().testTag("saas_heatmap_card")
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Live Student Density Meter",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 13.sp
                )
                Text(
                    text = "Resource allocation feedback tool sold to University Administrations.",
                    fontSize = 10.sp,
                    color = ElegantTextDim,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Hotspot 1: Delhi
                HeatmapProgressBar("DTU Delhi Coding Lounge", 0.92f, "💻 OVERCROWDED")
                Spacer(modifier = Modifier.height(8.dp))
                // Hotspot 2: AP
                HeatmapProgressBar("AP Engineering Research Cafe", 0.44f, "☕ MODERATE")
                Spacer(modifier = Modifier.height(8.dp))
                // Hotspot 3: Lucknow
                HeatmapProgressBar("Lucknow Biotech Lab Corridor", 0.12f, "🔬 EMPTY")
                Spacer(modifier = Modifier.height(8.dp))
                // Hotspot 4: Stanford
                HeatmapProgressBar("Stanford Exchange Node", 0.55f, "🌲 BALANCED")
            }
        }
        
        Spacer(modifier = Modifier.height(18.dp))

        // API status verification
        val isKeyConfigured = BuildConfig.GEMINI_API_KEY.isNotEmpty() && BuildConfig.GEMINI_API_KEY != "MY_GEMINI_API_KEY"
        Card(
            colors = CardDefaults.cardColors(containerColor = ElegantBackground),
            border = BorderStroke(1.dp, if (isKeyConfigured) ElegantCyan else Color(0xFFFFCC00)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isKeyConfigured) Icons.Default.CloudQueue else Icons.Default.CloudOff,
                    contentDescription = "Cloud",
                    tint = if (isKeyConfigured) ElegantCyan else Color(0xFFFFCC00)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (isKeyConfigured) "REAL GEMINI API ONLINE" else "GEMINI API KEY MISSING [MOCK ACTIVE]",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 12.sp
                    )
                    Text(
                        text = if (isKeyConfigured) "Bots responses use models/gemini-3.5-flash with student system prompts." else "Using high-fidelity Plan B local response engine. Inject key into AI Studio secrets panel for LLM chats.",
                        fontSize = 11.sp,
                        color = ElegantTextDim
                    )
                }
            }
        }
    }
}

@Composable
fun HeatmapProgressBar(name: String, percentage: Float, statusLabel: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(name, color = Color.White, fontSize = 11.sp)
            Text(statusLabel, color = if (percentage > 0.8f) Color(0xFFEF4444) else if (percentage > 0.3f) Color(0xFFFBBF24) else ElegantCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(3.dp))
        LinearProgressIndicator(
            progress = { percentage },
            color = if (percentage > 0.8f) Color(0xFFEF4444) else if (percentage > 0.3f) Color(0xFFFBBF24) else ElegantCyan,
            trackColor = Color(0xFF475569),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp))
        )
    }
}
