package com.gtavi.companion.ui.draw

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gtavi.companion.core.data.model.LuckyDraw
import com.gtavi.companion.ui.components.*
import com.gtavi.companion.ui.home.CountdownParts
import com.gtavi.companion.ui.home.toCountdownParts
import com.gtavi.companion.ui.theme.*

@Composable
fun LuckyDrawScreen(
    onNotEnoughCoins: () -> Unit,
    viewModel: LuckyDrawViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var activeEntryDraw by remember { mutableStateOf<LuckyDraw?>(null) }

    LaunchedEffect(state.toastMessage) {
        state.toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            if (msg.contains("Not enough coins")) onNotEnoughCoins()
            viewModel.clearToast()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Lucky Draw",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = OnBackground
            )
            state.user?.let { CoinBalancePill(balance = it.coinBalance) }
        }

        // Summary card
        GradientCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            brush = GTAVIGradients.brandDiagonal
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("🎁", fontSize = 40.sp)
                Column {
                    Text(
                        "Win Exclusive Rewards",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = OnBackground
                    )
                    Text(
                        "Earn coins, enter draws, win big.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnBackground.copy(alpha = 0.8f)
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        SectionHeader(
            title = "Available Draws",
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(12.dp))

        if (state.isLoading) {
            repeat(2) {
                ShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        } else if (state.draws.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🎲", fontSize = 48.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("No active draws right now.", color = OnSurfaceMuted)
                }
            }
        } else {
            state.draws.forEach { draw ->
                val entryCount = state.entryCountMap[draw.id] ?: 0
                val countdownMillis = state.drawCountdownMap[draw.id] ?: 0L
                DrawCard(
                    draw = draw,
                    entryCount = entryCount,
                    countdownMillis = countdownMillis,
                    userBalance = state.user?.coinBalance ?: 0L,
                    onParticipate = { activeEntryDraw = draw },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(12.dp))
            }
        }

        // Rules card
        DrawRulesCard(modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(Modifier.height(24.dp))
    }

    // Participation Entry Bottom Sheet
    activeEntryDraw?.let { draw ->
        ParticipationBottomSheet(
            draw = draw,
            userBalance = state.user?.coinBalance ?: 0L,
            initialName = state.user?.displayName ?: "",
            onDismiss = { activeEntryDraw = null },
            onSubmit = { name, phone ->
                viewModel.enterDraw(draw, name, phone)
                activeEntryDraw = null
            }
        )
    }
}

@Composable
private fun DrawCard(
    draw: LuckyDraw,
    entryCount: Int,
    countdownMillis: Long,
    userBalance: Long,
    onParticipate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val accentColor = runCatching {
        Color(android.graphics.Color.parseColor(draw.accentColor))
    }.getOrDefault(NeonPink)
    val canParticipate = userBalance >= draw.entryFeeCoins

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, accentColor.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Accent stripe on left
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(accentColor)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(draw.iconEmoji, fontSize = 32.sp)
                        Column {
                            Text(
                                draw.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = OnBackground
                            )
                            Text(
                                draw.prizeName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = accentColor
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        InfoPill("${draw.totalWinners} Winners")
                        Spacer(Modifier.height(4.dp))
                        InfoPill("Your Entries: $entryCount", tint = CoinGold)
                    }
                }

                // Sponsor Instagram badge if sponsored
                if (!draw.sponsorInstagramUrl.isNullOrBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF2A0826))
                            .border(1.dp, Color(0xFFE1306C).copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .clickable {
                                runCatching {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(draw.sponsorInstagramUrl))
                                    context.startActivity(intent)
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("📸", fontSize = 16.sp)
                            Text(
                                "Sponsored by ${draw.sponsorName ?: "@walld.eposters"}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFFF528E)
                            )
                        }
                        Text(
                            "Instagram ↗",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFFF528E)
                        )
                    }
                }

                NeonDivider()

                // Winner countdown & entry fee
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Winner Announcement (Oct 14, 8:00 PM)",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceMuted
                        )
                        val parts = countdownMillis.toCountdownParts()
                        Text(
                            "${parts.days}d ${parts.hours}h ${parts.minutes}m ${parts.seconds}s",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = WarningAmber
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("🪙", fontSize = 14.sp)
                        Text(
                            "${draw.entryFeeCoins} Coins",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = CoinGold
                        )
                    }
                }

                // Note
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF220815))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "More entries = higher chance of winning",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = OnBackground.copy(alpha = 0.9f)
                    )
                }

                GradientButton(
                    text = if (canParticipate) "Participate" else "Not Enough Coins (${draw.entryFeeCoins})",
                    onClick = onParticipate,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParticipationBottomSheet(
    draw: LuckyDraw,
    userBalance: Long,
    initialName: String = "",
    onDismiss: () -> Unit,
    onSubmit: (name: String, phone: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var fullName by remember { mutableStateOf(initialName) }
    var phoneNumber by remember { mutableStateOf("") }
    var agreedToPolicy by remember { mutableStateOf(false) }

    val canAfford = userBalance >= draw.entryFeeCoins
    val isFormValid = fullName.isNotBlank() && phoneNumber.isNotBlank() && agreedToPolicy && canAfford

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Background,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(48.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(SurfaceVariant)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 40.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Draw Title
            Text(
                text = draw.title,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                ),
                color = OnBackground
            )
            Text(
                text = "Complete the details below",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceMuted
            )

            // Full Name Input
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                placeholder = { Text("Full Name", color = OnSurfaceMuted) },
                leadingIcon = {
                    Icon(Icons.Filled.Person, contentDescription = "Full Name", tint = NeonPink)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonPink,
                    unfocusedBorderColor = SurfaceVariant,
                    focusedContainerColor = Surface,
                    unfocusedContainerColor = Surface,
                    focusedTextColor = OnBackground,
                    unfocusedTextColor = OnBackground
                ),
                singleLine = true
            )

            // Phone Number Input
            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                placeholder = { Text("Phone Number", color = OnSurfaceMuted) },
                leadingIcon = {
                    Icon(Icons.Filled.Phone, contentDescription = "Phone Number", tint = NeonPink)
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonPink,
                    unfocusedBorderColor = SurfaceVariant,
                    focusedContainerColor = Surface,
                    unfocusedContainerColor = Surface,
                    focusedTextColor = OnBackground,
                    unfocusedTextColor = OnBackground
                ),
                singleLine = true
            )

            // Coin Info Box
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Entry Fee",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = OnBackground
                        )
                        Text(
                            "${draw.entryFeeCoins} Coins",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = CoinGold
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Available Coins",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = OnBackground
                        )
                        Text(
                            "$userBalance",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (canAfford) CorrectGreen else WrongRed
                        )
                    }
                }
            }

            // Note Badge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF330D1E))
                    .border(1.dp, NeonPink.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "More entries = Higher chance of winning.",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = OnBackground,
                    textAlign = TextAlign.Center
                )
            }

            // Privacy Policy agreement line & Checkbox
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "By submitting your entry, you agree to our Privacy Policy",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceMuted,
                    textAlign = TextAlign.Center
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { agreedToPolicy = !agreedToPolicy }
                ) {
                    Checkbox(
                        checked = agreedToPolicy,
                        onCheckedChange = { agreedToPolicy = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = NeonPink,
                            checkmarkColor = OnBackground,
                            uncheckedColor = OnSurfaceMuted
                        )
                    )
                    Text(
                        "I agree to the Privacy Policy",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnBackground
                    )
                }
            }

            // Submit Button
            GradientButton(
                text = if (!canAfford) "Not Enough Coins" else "Submit Entry",
                onClick = {
                    if (isFormValid) {
                        onSubmit(fullName.trim(), phoneNumber.trim())
                    }
                },
                enabled = isFormValid,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun DrawRulesCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Gavel, contentDescription = null, tint = NeonPink, modifier = Modifier.size(20.dp))
                Text(
                    "Lucky Draw Rules",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = OnBackground
                )
            }
            val rules = listOf(
                "Each entry costs coins — no real-money purchase required",
                "More entries = higher chance of winning",
                "Multiple entries per draw are allowed",
                "Winners are announced on October 14 at 8:00 PM",
                "Accurate information is required for prize delivery",
                "No purchase necessary — entries earned via free activities"
            )
            rules.forEach { rule ->
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = CorrectGreen,
                        modifier = Modifier.size(16.dp).padding(top = 2.dp)
                    )
                    Text(rule, style = MaterialTheme.typography.bodySmall, color = OnSurface)
                }
            }
        }
    }
}

@Composable
private fun InfoPill(text: String, tint: Color = OnSurfaceMuted) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceVariant)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = tint)
    }
}
