package com.example.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HiringListingEntity
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RadarScreen(
    viewModel: LobbyViewModel,
    onNavigateToChat: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val listings by viewModel.activeListings.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val rangeKm by viewModel.radarRange.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()

    var selectedContractor by remember { mutableStateOf<HiringListingEntity?>(null) }

    // Continuous rotation for radar sweep
    val infiniteTransition = rememberInfiniteTransition(label = "RadarSweep")
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Angle"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ElegantBackground) // Elegant Dark background
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top High-Tech Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "DISCOVERY RADAR",
                    style = MaterialTheme.typography.titleMedium,
                    color = ElegantCyan, // Elegant Neon Cyan
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "Scanning Global Node Core",
                    style = MaterialTheme.typography.bodySmall,
                    color = ElegantTextDim
                )
            }

            // Wallet Chip
            Surface(
                color = ElegantCardBackground,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ElegantBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🪙 ${userProfile?.tokens ?: 0} \$LOBBY",
                        fontWeight = FontWeight.Bold,
                        color = ElegantCyan, // Glowing Cyan
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Range Controller Slider
        Card(
            colors = CardDefaults.cardColors(containerColor = ElegantCardBackground),
            border = BorderStroke(1.dp, ElegantBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Radar,
                            contentDescription = "Radar",
                            tint = ElegantCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Vector Sweep Bounds",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 14.sp
                        )
                    }
                    Text(
                        text = if (rangeKm >= 1000f) "${"%.0f".format(rangeKm)} KM" else "${"%.1f".format(rangeKm)} KM",
                        fontWeight = FontWeight.Bold,
                        color = ElegantCyan,
                        fontSize = 14.sp
                    )
                }

                Slider(
                    value = rangeKm,
                    onValueChange = { viewModel.radarRange.value = it },
                    valueRange = 5f..15000f,
                    colors = SliderDefaults.colors(
                        thumbColor = ElegantCyan,
                        activeTrackColor = ElegantCyanDim,
                        inactiveTrackColor = ElegantBorder
                    ),
                    modifier = Modifier.testTag("radar_range_slider")
                )

                Text(
                    text = "UP Node to MIT & Stanford. Slide to scan worldwide high-trust campus networks.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.LightGray,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.weight(0.1f))

        // RADAR CANVAS DISK
        Box(
            modifier = Modifier
                .size(280.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(ElegantCyanDark, ElegantBackground),
                        radius = 450f
                    )
                )
                .border(2.dp, ElegantCyan, CircleShape)
                .testTag("radar_scanning_disk"),
            contentAlignment = Alignment.Center
        ) {
            // Draw radar background, sweeps, and node markers
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2, size.height / 2)
                val radiusMax = size.width / 2

                // concentric rings
                drawCircle(color = ElegantCyanDark, radius = radiusMax * 0.25f, style = Stroke(width = 1f))
                drawCircle(color = ElegantCyanDark, radius = radiusMax * 0.50f, style = Stroke(width = 1f))
                drawCircle(color = ElegantCyanDark, radius = radiusMax * 0.75f, style = Stroke(width = 1f))
                drawCircle(color = ElegantCyan, radius = radiusMax, style = Stroke(width = 2.5f))

                // Axis crosshairs
                drawLine(color = ElegantCyanDark, start = Offset(0f, center.y), end = Offset(size.width, center.y), strokeWidth = 1f)
                drawLine(color = ElegantCyanDark, start = Offset(center.x, 0f), end = Offset(center.x, size.height), strokeWidth = 1f)

                // The glowing sweeping line
                val angleRad = Math.toRadians(sweepAngle.toDouble())
                val sweepX = center.x + radiusMax * cos(angleRad).toFloat()
                val sweepY = center.y + radiusMax * sin(angleRad).toFloat()

                drawLine(
                    color = ElegantCyan.copy(alpha = 0.8f),
                    start = center,
                    end = Offset(sweepX, sweepY),
                    strokeWidth = 3f
                )

                // Fill sweep wedge aura (simulated by multiple transparent sweeps)
                for (i in 1..25) {
                    val trailAngleRad = Math.toRadians((sweepAngle - i * 1.5f).toDouble())
                    val trailX = center.x + radiusMax * cos(trailAngleRad).toFloat()
                    val trailY = center.y + radiusMax * sin(trailAngleRad).toFloat()
                    drawLine(
                        color = ElegantCyan.copy(alpha = 0.4f / i),
                        start = center,
                        end = Offset(trailX, trailY),
                        strokeWidth = 2.5f
                    )
                }
            }

            // overlaying coordinates of student nodes on radar disc relative to user
            listings.forEach { node ->
                // Project node dynamically based on selected range vector
                if (node.distanceKm <= rangeKm) {
                    // Mapping coordinate using mock angle and normalized scale
                    val normalizedDist = node.distanceKm / rangeKm
                    // Seed dynamic angles per student to separate them on rotation
                    val angleOffset = when (node.studentId) {
                        "aryan_bot" -> 45f
                        "sara_bot" -> 135f
                        "priya_figma" -> 220f
                        "rahul_dsa" -> 300f
                        "alex_ethics" -> 0f
                        else -> 100f
                    }
                    val nodeAngleRad = Math.toRadians(angleOffset.toDouble())
                    val maxCanvasRadius = 140.dp.value // 280 / 2
                    val distanceFactor = normalizedDist.coerceIn(0.08, 0.95)
                    val offsetDistance = maxCanvasRadius * distanceFactor

                    val nodeX = offsetDistance * cos(nodeAngleRad)
                    val nodeY = offsetDistance * sin(nodeAngleRad)

                    Box(
                        modifier = Modifier
                            .offset(x = nodeX.dp, y = nodeY.dp)
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(ElegantCyan, ElegantCyanDark)
                                )
                            )
                            .border(1.5.dp, Color.White, CircleShape)
                            .clickable { selectedContractor = node },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(node.avatarEmoji, fontSize = 16.sp)
                    }
                }
            }

            // Centered User indicator
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(2.dp, ElegantCyan, CircleShape)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Scanning Status message
        Text(
            text = "📡 Scanning: ${listings.filter { it.distanceKm <= rangeKm }.size} College Nodes within selected grid.",
            color = ElegantCyan,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.weight(0.1f))

        // Selected Node Quick-View Card
        if (selectedContractor != null) {
            val contractor = selectedContractor!!
            Card(
                colors = CardDefaults.cardColors(containerColor = ElegantCardBackground),
                border = BorderStroke(1.dp, ElegantCyan),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("radar_quick_view_card")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(ElegantBackground, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(contractor.avatarEmoji, fontSize = 22.sp)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = contractor.name,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 15.sp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "⚡Node Verified",
                                        color = ElegantCyan,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = contractor.skillTitle,
                                    color = ElegantTextDim,
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                            }
                        }

                        // Rating badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Rating",
                                tint = Color(0xFFFBBF24),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${contractor.rating}",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = contractor.bio,
                        fontSize = 12.sp,
                        color = ElegantTextDim,
                        lineHeight = 16.sp,
                        maxLines = 2
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "DISTANCE FROM YOU",
                                fontSize = 9.sp,
                                color = ElegantTextDim,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (contractor.distanceKm >= 100.0) "${"%,.0f".format(contractor.distanceKm)} km" else "${"%.1f".format(contractor.distanceKm)} km",
                                fontWeight = FontWeight.Bold,
                                color = ElegantCyan,
                                fontSize = 13.sp
                            )
                        }

                        Row {
                            if (contractor.studentId == "aryan_bot" || contractor.studentId == "sara_bot") {
                                OutlinedButton(
                                    onClick = { onNavigateToChat(contractor.studentId) },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ElegantCyan),
                                    border = BorderStroke(1.dp, ElegantCyan),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.height(36.dp).testTag("quick_view_chat_button")
                                ) {
                                    Text("Ping Bot", fontSize = 11.sp)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                            }

                            Button(
                                onClick = { viewModel.hireContractor(contractor) },
                                colors = ButtonDefaults.buttonColors(containerColor = ElegantCyan),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.height(36.dp).testTag("quick_view_hire_button")
                            ) {
                                Text(
                                    text = "Hire @ ${contractor.ratePerHour} \$LOBBY",
                                    color = ElegantBackground,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Friendly guide when no node is selected
            Card(
                colors = CardDefaults.cardColors(containerColor = ElegantCardBackground.copy(alpha = 0.5f)),
                border = BorderStroke(1.dp, ElegantBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search Info",
                        tint = ElegantTextDim,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Tap any flashing cyan Node signal on findings grid to view profile and invoke instant freelance student contracts.",
                        fontSize = 12.sp,
                        color = ElegantTextDim,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}
