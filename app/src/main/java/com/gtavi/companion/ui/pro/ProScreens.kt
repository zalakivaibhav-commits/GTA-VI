package com.gtavi.companion.ui.pro

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gtavi.companion.service.BillingState
import com.gtavi.companion.ui.components.*
import com.gtavi.companion.ui.theme.*

// ── Pro Gate Screen (contextual lock prompt) ──────────────────────────────────

@Composable
fun ProGateScreen(
    featureName: String,
    onUnlock: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.Start)
        ) {
            Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = OnBackground)
        }
        Spacer(Modifier.weight(1f))

        // Animated lock
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(GTAVIGradients.brandDiagonal),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Lock,
                contentDescription = null,
                tint = OnBackground,
                modifier = Modifier.size(48.dp)
            )
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "$featureName",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = NeonPink,
            textAlign = TextAlign.Center
        )
        Text(
            "PRO Feature",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = OnBackground
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "This content is exclusive to Pro members. Unlock once and enjoy everything forever.",
            style = MaterialTheme.typography.bodyMedium,
            color = OnSurfaceMuted,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(32.dp))
        GradientButton(
            text = "Unlock Pro — ₹200",
            onClick = onUnlock,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        TextButton(onClick = onBack) {
            Text("Maybe Later", color = OnSurfaceMuted)
        }
        Spacer(Modifier.weight(1f))
    }
}

// ── Full Pro Paywall Screen ───────────────────────────────────────────────────

@Composable
fun ProPaywallScreen(
    onBack: () -> Unit,
    viewModel: ProViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? Activity

    LaunchedEffect(state.billingState) {
        when (val bs = state.billingState) {
            is BillingState.PurchaseSuccess -> {
                Toast.makeText(context, "🎉 Welcome to Pro!", Toast.LENGTH_LONG).show()
                onBack()
            }
            is BillingState.Error -> {
                Toast.makeText(context, bs.message, Toast.LENGTH_SHORT).show()
            }
            else -> {}
        }
    }

    LaunchedEffect(state.restoreResult) {
        state.restoreResult?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearRestoreResult()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
    ) {
        // Top bar
        IconButton(
            onClick = onBack,
            modifier = Modifier.padding(8.dp)
        ) {
            Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = OnBackground)
        }

        // Hero section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(GTAVIGradients.brandDiagonal),
                contentAlignment = Alignment.Center
            ) {
                Text("⭐", fontSize = 36.sp)
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "Unlock Pro",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = OnBackground
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Unlock exclusive features and take the GTA-VI experience to the next level",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceMuted,
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(32.dp))

        // Feature list
        val features = listOf(
            Triple(Icons.Filled.Home, "Premium Property Database",
                "Browse a hand-curated list of in-game properties and locations as they're revealed."),
            Triple(Icons.Filled.Map, "Advanced Map",
                "Unlock the full interactive map with searchable pins for every confirmed location."),
            Triple(Icons.Filled.DirectionsCar, "Premium Vehicle Information",
                "Details on vehicles as Rockstar reveals them — types, locations, and what's notable."),
            Triple(Icons.Filled.PhotoLibrary, "Premium Gallery",
                "Access an expanded gallery of official art and screenshots as new ones are released."),
            Triple(Icons.Filled.NotificationsActive, "Premium Alerts",
                "Get push notifications the moment new trailers or news drop — before the free feed updates."),
            Triple(Icons.Filled.Block, "Ad-Free Experience",
                "Remove all banner and interstitial ads app-wide.")
        )

        features.forEach { (icon, title, description) ->
            FeatureRow(icon = icon, title = title, description = description)
        }

        Spacer(Modifier.height(32.dp))

        // Price and CTA
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Price badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(GTAVIGradients.brandHorizontal)
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "₹200.00",
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = OnBackground
                    )
                    Text(
                        "One-time purchase — no subscription",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnBackground.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Purchase button
            when (state.billingState) {
                is BillingState.Loading -> {
                    CircularProgressIndicator(color = NeonPink)
                }
                else -> {
                    GradientButton(
                        text = "Unlock Pro",
                        onClick = { activity?.let { viewModel.purchase(it) } },
                        enabled = activity != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Restore purchases
            if (state.isRestoring) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = NeonPink)
            } else {
                TextButton(onClick = viewModel::restorePurchases) {
                    Text("Restore Purchase", color = OnSurfaceMuted)
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                "🔒 Secure payment through Google Play",
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceDisabled
            )
            Spacer(Modifier.height(32.dp))

            // Legal
            Text(
                "Grand Theft Auto VI is a trademark of Take-Two Interactive Software, Inc.\n" +
                        "GTA-VI Companion is an unofficial fan companion app and is not affiliated with,\n" +
                        "endorsed by, or connected to Rockstar Games or Take-Two Interactive.",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                color = OnSurfaceDisabled,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun FeatureRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = NeonPink, modifier = Modifier.size(22.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = OnBackground,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    Icons.Filled.Lock,
                    contentDescription = null,
                    tint = OnSurfaceDisabled,
                    modifier = Modifier.size(14.dp)
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(description, style = MaterialTheme.typography.bodySmall, color = OnSurfaceMuted)
        }
    }
    NeonDivider(modifier = Modifier.padding(horizontal = 24.dp))
}
