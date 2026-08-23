package com.gtavi.companion.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gtavi.companion.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    username: String,
    coinBalance: Long,
    unreadNotifCount: Int,
    onProfileClick: () -> Unit,
    onCoinClick: () -> Unit,
    onNotifClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = "Welcome,",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceMuted
                )
                Text(
                    text = username,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = OnBackground
                )
            }
        },
        actions = {
            // Coin balance pill
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(GTAVIGradients.coinGold)
                    .clickable(onClick = onCoinClick)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("🪙", fontSize = 14.sp)
                    Text(
                        text = formatCoins(coinBalance),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = Background
                    )
                }
            }
            Spacer(Modifier.width(8.dp))

            // Notification bell
            Box {
                IconButton(onClick = onNotifClick) {
                    Icon(
                        imageVector = Icons.Filled.Notifications,
                        contentDescription = "Notifications",
                        tint = OnSurface
                    )
                }
                if (unreadNotifCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-4).dp, y = 4.dp)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(NeonPink),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (unreadNotifCount > 9) "9+" else unreadNotifCount.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = OnBackground
                        )
                    }
                }
            }

            // Profile icon
            IconButton(onClick = onProfileClick) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = "Profile",
                    tint = OnSurface
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Surface,
            titleContentColor = OnBackground,
            actionIconContentColor = OnSurface
        ),
        modifier = modifier
    )
}

private fun formatCoins(balance: Long): String {
    return when {
        balance >= 1_000_000 -> "${balance / 1_000_000}M"
        balance >= 1_000 -> "${balance / 1_000}K"
        else -> balance.toString()
    }
}
