package com.gtavi.companion.ui.profile

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gtavi.companion.core.data.model.Transaction
import com.gtavi.companion.ui.components.*
import com.gtavi.companion.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.isSignedOut) {
        if (state.isSignedOut) onBack()
    }
    LaunchedEffect(state.deleteError) {
        state.deleteError?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearDeleteError()
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = Surface,
            title = { Text("Delete Account", color = WrongRed, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "This will permanently delete your account, coins, and all data. This action cannot be undone.",
                    color = OnSurface
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.deleteAccount()
                }) {
                    Text("Delete Permanently", color = WrongRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = OnSurfaceMuted)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = OnBackground)
                }
                Text(
                    "Profile",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = OnBackground
                )
            }
        }

        // User avatar + info
        item {
            val user = state.user
            GradientCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                brush = GTAVIGradients.brandDiagonal
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(SurfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            (user?.displayName?.firstOrNull() ?: 'A').toString().uppercase(),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = NeonPink
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        user?.displayName ?: "Agent",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = OnBackground
                    )
                    if (user?.email?.isNotBlank() == true) {
                        Text(user.email, style = MaterialTheme.typography.bodySmall, color = OnBackground.copy(alpha = 0.7f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatChip("🪙 ${user?.coinBalance ?: 0}", "Coins")
                        StatChip("🔥 ${user?.dailyStreak ?: 0}", "Streak")
                        if (user?.isPro == true) {
                            StatChip("⭐ Pro", "Status")
                        }
                    }
                }
            }
        }

        // Referral code
        state.user?.referralCode?.let { code ->
            if (code.isNotBlank()) {
                item {
                    Spacer(Modifier.height(16.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Referral Code", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                                Text(
                                    code,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = NeonPink
                                )
                            }
                            IconButton(onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "Join GTA-VI Companion! Use my referral code: $code")
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share referral code"))
                            }) {
                                Icon(Icons.Filled.Share, contentDescription = "Share", tint = NeonPink)
                            }
                        }
                    }
                }
            }
        }

        // Transaction history
        if (state.transactions.isNotEmpty()) {
            item {
                Spacer(Modifier.height(20.dp))
                SectionHeader(
                    title = "Transaction History",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(8.dp))
            }
            items(state.transactions) { tx ->
                TransactionRow(tx = tx)
            }
        }

        // Settings section
        item {
            Spacer(Modifier.height(20.dp))
            SectionHeader(title = "Settings", modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(8.dp))
        }

        item {
            val ctx = LocalContext.current
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SettingsItem(Icons.Filled.Policy, "Privacy Policy") {
                    ctx.startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse("https://your-site.com/privacy")) // Replace
                    )
                }
                SettingsItem(Icons.Filled.Gavel, "Terms of Service") {
                    ctx.startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse("https://your-site.com/terms")) // Replace
                    )
                }
                SettingsItem(Icons.Filled.Logout, "Sign Out") {
                    viewModel.signOut()
                }
                SettingsItem(Icons.Filled.DeleteForever, "Delete Account", tint = WrongRed) {
                    showDeleteDialog = true
                }
            }
        }

        // Legal footer
        item {
            Spacer(Modifier.height(24.dp))
            Text(
                "Grand Theft Auto VI is a trademark of Take-Two Interactive Software, Inc.\n" +
                        "GTA-VI Companion is an unofficial fan app, not affiliated with Rockstar Games.",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                color = OnSurfaceDisabled,
                modifier = Modifier.padding(horizontal = 24.dp),
                lineHeight = 14.sp
            )
        }
    }

    if (state.isDeleting) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = NeonPink)
        }
    }
}

@Composable
private fun StatChip(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = OnBackground)
        Text(label, style = MaterialTheme.typography.labelSmall, color = OnBackground.copy(alpha = 0.6f))
    }
}

@Composable
private fun TransactionRow(tx: Transaction) {
    val isEarn = tx.type == "earn"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (isEarn) CorrectGreen.copy(alpha = 0.2f) else WrongRed.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isEarn) Icons.Filled.Add else Icons.Filled.Remove,
                    contentDescription = null,
                    tint = if (isEarn) CorrectGreen else WrongRed,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(
                    tx.source.replaceFirstChar { it.uppercase() }.replace("_", " "),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = OnBackground
                )
                tx.timestamp?.toDate()?.let { date ->
                    Text(
                        SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(date),
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceMuted
                    )
                }
            }
        }
        Text(
            "${if (isEarn) "+" else "-"}${tx.amount} 🪙",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = if (isEarn) CorrectGreen else WrongRed
        )
    }
}

@Composable
private fun SettingsItem(
    icon: ImageVector,
    label: String,
    tint: Color = OnSurface,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Surface)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = tint, modifier = Modifier.weight(1f))
        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = OnSurfaceDisabled, modifier = Modifier.size(16.dp))
    }
}
