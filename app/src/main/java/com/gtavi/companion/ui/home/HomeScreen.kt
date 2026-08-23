package com.gtavi.companion.ui.home

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.pager.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.gtavi.companion.core.data.model.NewsPost
import com.gtavi.companion.ui.components.*
import com.gtavi.companion.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    onNewsClick: (String) -> Unit,
    onPlayQuiz: () -> Unit,
    onLockedFeature: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    if (state.showDailyModal) {
        DailyRewardsModal(
            rewardItems = state.dailyRewardItems,
            onPlayQuiz = {
                viewModel.dismissDailyModal(dontShowAgain = true)
                onPlayQuiz()
            },
            onDismiss = { dontShow ->
                viewModel.dismissDailyModal(dontShowAgain = dontShow)
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // A — Hero banner
        item {
            HeroBannerSection(
                onCountdownClick = { /* scroll to countdown */ },
                onExclusiveClick = { onLockedFeature("Exclusive Content") },
                onWinPrizesClick = { /* scroll to draw */ },
                onNewsClick = { /* scroll to news */ }
            )
        }

        // B — Countdown
        item {
            val parts = state.countdownMillis.toCountdownParts()
            CountdownSection(parts = parts)
        }

        // C — Pro quick access bar
        item {
            ProQuickAccessBar(onLockedFeature = onLockedFeature)
        }

        // D — Latest News
        item {
            Spacer(Modifier.height(20.dp))
            SectionHeader(
                title = "Latest News",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(12.dp))
        }

        if (state.isNewsLoading) {
            items(3) {
                ShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        } else {
            items(state.newsPosts.take(5)) { post ->
                NewsCard(post = post, onClick = { onNewsClick(post.id) })
                Spacer(Modifier.height(8.dp))
            }
            item {
                TextButton(
                    onClick = { /* All news — future screen */ },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        "View All News →",
                        color = NeonPink,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

// ── Hero Banner ───────────────────────────────────────────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HeroBannerSection(
    onCountdownClick: () -> Unit,
    onExclusiveClick: () -> Unit,
    onWinPrizesClick: () -> Unit,
    onNewsClick: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()

    // Auto-scroll
    LaunchedEffect(Unit) {
        while (true) {
            delay(4000L)
            val nextPage = (pagerState.currentPage + 1) % 3
            pagerState.animateScrollToPage(nextPage)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            BannerSlide(page = page)
        }

        // Pager dots
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 54.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            repeat(3) { i ->
                Box(
                    modifier = Modifier
                        .size(if (pagerState.currentPage == i) 20.dp else 8.dp, 8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (pagerState.currentPage == i) NeonPink else OnSurfaceDisabled)
                )
            }
        }

        // Quick-link buttons overlay
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(ScrimDark)
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            QuickLinkButton("🕐", "Countdown", onCountdownClick)
            QuickLinkButton("⭐", "Exclusive", onExclusiveClick)
            QuickLinkButton("🎁", "Win Prizes", onWinPrizesClick)
            QuickLinkButton("📰", "News", onNewsClick)
        }
    }
}

@Composable
private fun BannerSlide(page: Int) {
    val gradients = listOf(
        Brush.linearGradient(listOf(Color(0xFF1A0030), Color(0xFF6B0040), Color(0xFFFF2D6B))),
        Brush.linearGradient(listOf(Color(0xFF000D1A), Color(0xFF003366), Color(0xFF06B6D4))),
        Brush.linearGradient(listOf(Color(0xFF0D0028), Color(0xFF4B0082), Color(0xFFA855F7)))
    )
    val texts = listOf(
        "GTA-VI Awaits — Nov 19, 2026",
        "Explore Vice City & The Keys",
        "Compete. Earn. Win Prizes."
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradients[page]),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = "GTA-VI COMPANION",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 3.sp
                ),
                color = OnBackground
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = texts[page],
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurface,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun QuickLinkButton(emoji: String, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(emoji, fontSize = 20.sp)
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = OnSurface
        )
    }
}

// ── Countdown Section ─────────────────────────────────────────────────────────

@Composable
private fun CountdownSection(parts: CountdownParts) {
    GradientCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        brush = Brush.linearGradient(listOf(Color(0xFF1A001A), Surface))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Countdown to Release",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = OnBackground
            )
            Text(
                text = "November 19, 2026 — PS5 & Xbox Series X|S",
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceMuted,
                modifier = Modifier.padding(top = 2.dp, bottom = 16.dp)
            )
            CountdownClock(
                days = parts.days,
                hours = parts.hours,
                minutes = parts.minutes,
                seconds = parts.seconds
            )
        }
    }
}

// ── Pro Quick-Access Bar ──────────────────────────────────────────────────────

@Composable
private fun ProQuickAccessBar(onLockedFeature: (String) -> Unit) {
    val items = listOf(
        Triple("🏠", "Properties", "Premium Properties"),
        Triple("🗺️", "Adv. Map", "Advanced Map"),
        Triple("🖼️", "Gallery", "Premium Gallery")
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items.forEach { (emoji, label, feature) ->
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onLockedFeature(feature) },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(emoji, fontSize = 24.sp)
                    Text(
                        label,
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurface
                    )
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Pro",
                        tint = NeonPink,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

// ── News Card ────────────────────────────────────────────────────────────────

@Composable
private fun NewsCard(post: NewsPost, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Surface)
    ) {
        Column {
            AsyncImage(
                model = post.imageUrl.ifBlank { null },
                contentDescription = post.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(SurfaceVariant)
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = post.category.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonPink
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = post.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = OnBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = post.body.take(120) + if (post.body.length > 120) "…" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceMuted,
                    maxLines = 3
                )
            }
        }
    }
}

// ── Daily Rewards Modal ───────────────────────────────────────────────────────

@Composable
private fun DailyRewardsModal(
    rewardItems: List<String>,
    onPlayQuiz: () -> Unit,
    onDismiss: (Boolean) -> Unit
) {
    var dontShowAgain by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { onDismiss(dontShowAgain) },
        containerColor = Surface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("🎁", fontSize = 40.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Daily Rewards",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = OnBackground
                )
            }
        },
        text = {
            Column {
                val displayItems = rewardItems.ifEmpty {
                    listOf("Play today's Quiz", "Earn Coins", "Participate in Lucky Draw")
                }
                displayItems.forEach { item ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(NeonPink)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(item, style = MaterialTheme.typography.bodyMedium, color = OnSurface)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = dontShowAgain,
                        onCheckedChange = { dontShowAgain = it },
                        colors = CheckboxDefaults.colors(checkedColor = NeonPink)
                    )
                    Text(
                        "Don't show again today",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceMuted
                    )
                }
            }
        },
        confirmButton = {
            GradientButton(
                text = "Play Quiz",
                onClick = onPlayQuiz,
                modifier = Modifier.fillMaxWidth()
            )
        },
        dismissButton = {
            TextButton(onClick = { onDismiss(dontShowAgain) }) {
                Text("Later", color = OnSurfaceMuted)
            }
        }
    )
}
