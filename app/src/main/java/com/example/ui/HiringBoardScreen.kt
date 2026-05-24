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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.HiringListingEntity
import com.example.data.UserProfileEntity
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HiringBoardScreen(
    viewModel: LobbyViewModel,
    onNavigateToChat: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val listings by viewModel.activeListings.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    var selectedCategory by remember { mutableStateOf("All") }
    var selectedContractorForDetail by remember { mutableStateOf<HiringListingEntity?>(null) }
    var showMyNodeEditor by remember { mutableStateOf(false) }

    // Categories available
    val categories = listOf("All", "Tech", "Design", "Science", "Tutoring", "Writing")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ElegantBackground)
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
                    text = "CAMPUS MICRO-ECONOMY",
                    style = MaterialTheme.typography.titleMedium,
                    color = ElegantCyan,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "Lobby Talent & Escrow Contracting",
                    style = MaterialTheme.typography.bodySmall,
                    color = ElegantTextDim
                )
            }

            // Wallet Chip
            Surface(
                color = ElegantCardBackground,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ElegantBorder),
                modifier = Modifier.clickable { viewModel.claimTokenFaucet() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🪙 ${userProfile?.tokens ?: 0} \$LOBBY",
                        fontWeight = FontWeight.Bold,
                        color = ElegantCyan,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.AddCircle,
                        contentDescription = "Get Tokens",
                        tint = ElegantCyan,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // "My Broadcast Node / Toggle Hire" Widget
        userProfile?.let { profile ->
            Card(
                colors = CardDefaults.cardColors(containerColor = ElegantCardBackground),
                border = BorderStroke(1.dp, if (profile.isHireMeActive) ElegantCyan else ElegantBorder),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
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
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (profile.isHireMeActive) ElegantCyan else ElegantTextDim)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = if (profile.isHireMeActive) "SOLO GIG BROADCAST ACTIVE" else "SOLO GIG BROADCAST INACTIVE",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (profile.isHireMeActive) ElegantCyan else ElegantTextDim
                                )
                                Text(
                                    text = "Earn tokens when other student nodes hire you",
                                    fontSize = 10.sp,
                                    color = ElegantTextDim
                                )
                            }
                        }

                        Switch(
                            checked = profile.isHireMeActive,
                            onCheckedChange = { active ->
                                viewModel.updateUserProfile(
                                    name = profile.name,
                                    skillTitle = profile.mySkillTitle,
                                    rate = profile.mySkillRate,
                                    isHireMe = active
                                )
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ElegantCyan,
                                checkedTrackColor = ElegantCyanDark
                            ),
                            modifier = Modifier.testTag("hire_me_toggle")
                        )
                    }

                    if (profile.isHireMeActive) {
                        Divider(color = ElegantBorder, modifier = Modifier.padding(vertical = 10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = profile.mySkillTitle,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "My Rate: ${profile.mySkillRate} \$LOBBY / hour • Domain: ${profile.mySkillCategory}",
                                    fontSize = 12.sp,
                                    color = ElegantTextDim
                                )
                            }

                            IconButton(
                                onClick = { showMyNodeEditor = true },
                                modifier = Modifier.testTag("edit_broadcast_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit gig",
                                    tint = ElegantCyan
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Horizontal Skill Categories Row
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { category ->
                val selected = selectedCategory == category
                Surface(
                    onClick = { selectedCategory = category },
                    color = if (selected) ElegantCyanDim else ElegantCardBackground,
                    border = BorderStroke(1.dp, if (selected) ElegantCyan else ElegantBorder),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.testTag("filter_chip_$category")
                ) {
                    Text(
                        text = category,
                        color = if (selected) Color.White else ElegantTextDim,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Filter listings based on selections
        val filteredListings = listings.filter {
            selectedCategory == "All" || it.category.equals(selectedCategory, ignoreCase = true)
        }

        // Listings List
        if (filteredListings.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "No results",
                        tint = Color.Gray,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No active freelancers in this domain.",
                        color = Color.LightGray,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .testTag("listings_scroll_list"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredListings) { contractor ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ElegantCardBackground),
                        border = BorderStroke(1.dp, ElegantBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedContractorForDetail = contractor }
                            .testTag("student_card_${contractor.studentId}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(ElegantBackground),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(contractor.avatarEmoji, fontSize = 22.sp)
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = contractor.name,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            fontSize = 15.sp
                                        )
                                        Text(
                                            text = contractor.skillTitle,
                                            color = ElegantCyan,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                // Rate Chip
                                Text(
                                    text = "🪙 ${contractor.ratePerHour}/hr",
                                    fontWeight = FontWeight.Bold,
                                    color = ElegantCyan,
                                    fontSize = 13.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = contractor.bio,
                                fontSize = 12.sp,
                                color = ElegantTextDim,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 16.sp
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Footnote detailing node parameters
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = "Location",
                                        tint = Color.Gray,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = contractor.nodeLocationName,
                                        color = Color.Gray,
                                        fontSize = 11.sp
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "Rating",
                                        tint = Color(0xFFFBBF24),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "${contractor.rating}",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Details Modal Dialog
        selectedContractorForDetail?.let { listing ->
            Dialog(onDismissRequest = { selectedContractorForDetail = null }) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ElegantCardBackground),
                    border = BorderStroke(1.dp, ElegantCyan),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .testTag("contract_detail_dialog")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        // Title
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(listing.avatarEmoji, fontSize = 32.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = listing.name,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 18.sp
                                    )
                                    Text(
                                        text = "Category: ${listing.category}",
                                        color = ElegantTextDim,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            IconButton(onClick = { selectedContractorForDetail = null }) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = ElegantTextDim)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Professional details
                        Text(
                            text = "OFFICIAL SPECIALTY LINK",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = ElegantCyan
                        )
                        Text(
                            text = listing.skillTitle,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 15.sp,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )

                        Text(
                            text = "PORTFOLIO / PROFILE BIO",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = ElegantCyan
                        )
                        Text(
                            text = listing.bio,
                            color = ElegantTextDim,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Location/SSID verification parameters
                        Text(
                            text = "GEOFENCED ANCHOR NODE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = ElegantCyan
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Wifi, contentDescription = "SSID", tint = ElegantTextDim, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${listing.nodeLocationName} (${"%.1f".format(listing.distanceKm)} KM away)",
                                color = ElegantTextDim,
                                fontSize = 12.sp
                            )
                        }

                        Divider(color = ElegantBorder, modifier = Modifier.padding(vertical = 8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = "RATING SCORE", fontSize = 9.sp, color = ElegantTextDim)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Star, contentDescription = "Star", tint = Color(0xFFFBBF24), modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = "${listing.rating} / 5.0", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = "GIG RATE", fontSize = 9.sp, color = ElegantTextDim)
                                Text(text = "🪙 ${listing.ratePerHour} \$LOBBY / hr", color = ElegantCyan, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            if (listing.studentId == "aryan_bot" || listing.studentId == "sara_bot") {
                                OutlinedButton(
                                    onClick = {
                                        selectedContractorForDetail = null
                                        onNavigateToChat(listing.studentId)
                                    },
                                    border = BorderStroke(1.dp, ElegantCyan),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ElegantCyan),
                                    modifier = Modifier.weight(1f).testTag("dialog_ping_button")
                                ) {
                                    Text("Ping Chat", fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                            }

                            Button(
                                onClick = {
                                    viewModel.hireContractor(listing)
                                    selectedContractorForDetail = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ElegantCyan),
                                modifier = Modifier.weight(1.2f).testTag("dialog_hire_button")
                            ) {
                                Text("Engage Escrow", color = ElegantBackground, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // My Node Gig Editor Modal Dialog
        if (showMyNodeEditor) {
            var mySkill by remember { mutableStateOf(userProfile?.mySkillTitle ?: "") }
            var myRateStr by remember { mutableStateOf(userProfile?.mySkillRate?.toString() ?: "50") }
            val categoriesDrop = listOf("Tech", "Design", "Science", "Tutoring", "Writing")
            var myDropCategory by remember { mutableStateOf(userProfile?.mySkillCategory ?: "Tech") }

            Dialog(onDismissRequest = { showMyNodeEditor = false }) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ElegantCardBackground),
                    border = BorderStroke(1.dp, ElegantCyan),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .testTag("my_node_editor_dialog")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "EDIT BROADCAST NODE",
                            fontWeight = FontWeight.Bold,
                            color = ElegantCyan,
                            fontSize = 15.sp,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = mySkill,
                            onValueChange = { mySkill = it },
                            label = { Text("What gig services do you offer?") },
                            colors = TextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                focusedContainerColor = ElegantBackground,
                                unfocusedContainerColor = ElegantBackground
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("input_my_skill")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = myRateStr,
                            onValueChange = { myRateStr = it },
                            label = { Text("Ecosystem escrow rate (\$LOBBY / hr)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = TextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                focusedContainerColor = ElegantBackground,
                                unfocusedContainerColor = ElegantBackground
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("input_my_rate")
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text("Select domain category:", color = ElegantTextDim, fontSize = 12.sp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            categoriesDrop.filter { it != "All" }.forEach { cat ->
                                val selected = myDropCategory == cat
                                FilterChip(
                                    selected = selected,
                                    onClick = { myDropCategory = cat },
                                    label = { Text(cat, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ElegantCyanDim
                                    ),
                                    modifier = Modifier.testTag("dialog_chip_$cat")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { showMyNodeEditor = false },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cancel")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    val finalRate = myRateStr.toIntOrNull() ?: 50
                                    viewModel.updateUserProfile(
                                        name = userProfile?.name ?: "You",
                                        skillTitle = mySkill,
                                        rate = finalRate,
                                        isHireMe = userProfile?.isHireMeActive ?: true
                                    )
                                    showMyNodeEditor = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ElegantCyan),
                                modifier = Modifier.weight(1.2f).testTag("dialog_save_self_button")
                             ) {
                                 Text("Apply Settings", color = ElegantBackground, fontWeight = FontWeight.Bold)
                             }
                         }
                     }
                }
            }
        }
    }
}
