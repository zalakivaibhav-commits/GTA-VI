package com.gtavi.companion.ui.earn

import android.app.Activity
import android.widget.Toast
import androidx.compose.animation.*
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
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.ads.*
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.gtavi.companion.BuildConfig
import com.gtavi.companion.ui.components.*
import com.gtavi.companion.ui.theme.*

private const val REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917" // Test ID

@Composable
fun EarnCoinsScreen(
    onPlayQuiz: () -> Unit,
    viewModel: EarnViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? Activity

    // AdMob rewarded ad — skipped in fake-data mode
    var rewardedAd by remember { mutableStateOf<RewardedAd?>(null) }
    var isAdLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (BuildConfig.USE_FAKE_DATA) return@LaunchedEffect  // no AdMob in preview
        isAdLoading = true
        RewardedAd.load(
            context, REWARDED_AD_UNIT_ID, AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) { rewardedAd = ad; isAdLoading = false }
                override fun onAdFailedToLoad(error: LoadAdError) { rewardedAd = null; isAdLoading = false }
            }
        )
    }

    // Event collector
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is EarnEvent.ShowToast -> Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
            }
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
                "Quiz Center",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = OnBackground
            )
            CoinBalancePill(balance = state.coinBalance)
        }

        // Daily Streak Card
        StreakCard(
            streak = state.dailyStreak,
            badge = state.streakBadge,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(12.dp))

        // Play Daily Quiz Card
        DailyQuizCard(
            completedToday = state.quizCompletedToday,
            onPlay = onPlayQuiz,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(12.dp))

        // Watch & Earn Card
    WatchEarnCard(
            watchCount = state.adWatchCountToday,
            maxWatches = state.maxAdsPerDay,
            isAdLoading = isAdLoading,
            rewardedAd = rewardedAd,
            activity = activity,
            onRewardEarned = {
                viewModel.onAdWatchCompleted()
                if (!BuildConfig.USE_FAKE_DATA) {
                    // Reload ad for next watch
                    isAdLoading = true
                    RewardedAd.load(
                        context, REWARDED_AD_UNIT_ID, AdRequest.Builder().build(),
                        object : RewardedAdLoadCallback() {
                            override fun onAdLoaded(ad: RewardedAd) { rewardedAd = ad; isAdLoading = false }
                            override fun onAdFailedToLoad(e: LoadAdError) { rewardedAd = null; isAdLoading = false }
                        }
                    )
                }
            },
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(12.dp))

        // Telegram Card
        TelegramCard(
            claimed = state.telegramClaimed,
            onJoin = {
                // Open Telegram channel
                runCatching {
                    val intent = android.content.Intent(
                        android.content.Intent.ACTION_VIEW,
                        android.net.Uri.parse("https://t.me/your_channel") // Replace with your channel
                    )
                    context.startActivity(intent)
                }
            },
            onClaim = viewModel::onClaimTelegram,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun StreakCard(streak: Int, badge: String, modifier: Modifier = Modifier) {
    GradientCard(
        modifier = modifier.fillMaxWidth(),
        brush = Brush.linearGradient(listOf(Color(0xFF1A0A00), Color(0xFF3D1500), Surface))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("🔥", fontSize = 28.sp)
                    Column {
                        Text(
                            "Daily Streak",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = OnBackground
                        )
                        Text(
                            "$streak Days",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = WarningAmber
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(SurfaceVariant)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(badge, style = MaterialTheme.typography.labelMedium, color = CoinGold)
                }
            }
            Spacer(Modifier.height(12.dp))
            // 7-day pip tracker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                (1..7).forEach { day ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(
                                    if (day <= streak % 7) NeonPink
                                    else if (day <= streak) ElectricPurple
                                    else SurfaceVariant
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                day.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (day <= streak) OnBackground else OnSurfaceMuted
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text("D$day", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = OnSurfaceDisabled)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Complete today's quiz to continue your streak!",
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceMuted
            )
        }
    }
}

@Composable
private fun DailyQuizCard(
    completedToday: Boolean,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    GradientCard(
        modifier = modifier.fillMaxWidth(),
        brush = Brush.linearGradient(listOf(Color(0xFF001A2C), Surface))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("🧠", fontSize = 24.sp)
                Text(
                    "Play Daily Quiz",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = OnBackground
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                InfoChip("10 Questions")
                InfoChip("Earn Coins")
                InfoChip("Daily Reset")
            }
            Spacer(Modifier.height(12.dp))
            GradientButton(
                text = if (completedToday) "✓ Completed Today" else "Play Now",
                onClick = onPlay,
                enabled = !completedToday,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun WatchEarnCard(
    watchCount: Int,
    maxWatches: Int,
    isAdLoading: Boolean,
    rewardedAd: RewardedAd?,
    activity: Activity?,
    onRewardEarned: () -> Unit,
    modifier: Modifier = Modifier
) {
        val canWatch = if (BuildConfig.USE_FAKE_DATA) watchCount < maxWatches
                       else watchCount < maxWatches && rewardedAd != null && activity != null

        GradientCard(
            modifier = modifier.fillMaxWidth(),
            brush = Brush.linearGradient(listOf(Color(0xFF0A1A00), Surface))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("📺", fontSize = 24.sp)
                        Text(
                            "Watch & Earn Coins",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = OnBackground
                        )
                    }
                    Text(
                        "$watchCount/$maxWatches today",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceMuted
                    )
                }
                Spacer(Modifier.height(12.dp))
                GradientButton(
                    text = when {
                        watchCount >= maxWatches -> "Daily Limit Reached"
                        BuildConfig.USE_FAKE_DATA -> "Simulate Ad (+50 Coins)"
                        isAdLoading -> "Loading Ad…"
                        else -> "Watch & Earn 50 Coins"
                    },
                    onClick = {
                        if (BuildConfig.USE_FAKE_DATA) {
                            onRewardEarned()          // instant simulated reward
                        } else {
                            rewardedAd?.show(activity!!) { onRewardEarned() }
                        }
                    },
                    enabled = canWatch,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

@Composable
private fun TelegramCard(
    claimed: Boolean,
    onJoin: () -> Unit,
    onClaim: () -> Unit,
    modifier: Modifier = Modifier
) {
    GradientCard(
        modifier = modifier.fillMaxWidth(),
        brush = Brush.linearGradient(listOf(Color(0xFF001A33), Surface))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("✈️", fontSize = 28.sp)
                Column {
                    Text(
                        "Join Our Community",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = OnBackground
                    )
                    Text(
                        "Updates • Events • Giveaways",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceMuted
                    )
                }
                Spacer(Modifier.weight(1f))
                InfoChip("1,000 🪙")
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onJoin,
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.dp, CyanAccent),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Join Telegram", color = CyanAccent)
                }
                GradientButton(
                    text = if (claimed) "✓ Claimed" else "Claim Reward",
                    onClick = onClaim,
                    enabled = !claimed,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun InfoChip(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceVariant)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
    }
}
