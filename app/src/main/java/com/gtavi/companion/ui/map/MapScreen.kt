package com.gtavi.companion.ui.map

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.layout.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.gtavi.companion.core.data.model.MapLocation
import com.gtavi.companion.ui.components.*
import com.gtavi.companion.ui.theme.*

val mapCategories = listOf("all", "area", "heist", "collectible", "store", "easter-egg")
val categoryColors = mapOf(
    "area" to NeonPink,
    "heist" to WarningAmber,
    "collectible" to CyanAccent,
    "store" to CorrectGreen,
    "easter-egg" to ElectricPurple
)

@Composable
fun MapScreen(
    onLockedFeature: () -> Unit,
    viewModel: MapViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val locations by viewModel.filteredLocations.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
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
                "Map",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = OnBackground
            )
            if (!state.isPro) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(GTAVIGradients.brandHorizontal)
                        .clickable(onClick = onLockedFeature)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        "🔓 Advanced Map",
                        style = MaterialTheme.typography.labelMedium,
                        color = OnBackground
                    )
                }
            }
        }

        // Pro search + category filter
        if (state.isPro) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = viewModel::setSearchQuery,
                placeholder = { Text("Search locations…", color = OnSurfaceMuted) },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = OnSurfaceMuted)
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonPink,
                    unfocusedBorderColor = OnSurfaceDisabled,
                    cursorColor = NeonPink,
                    focusedTextColor = OnBackground,
                    unfocusedTextColor = OnBackground
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(8.dp))
            // Category chips
            ScrollableRow(
                modifier = Modifier.padding(horizontal = 16.dp),
                categories = mapCategories,
                selected = state.selectedCategory,
                onSelect = viewModel::setCategory
            )
            Spacer(Modifier.height(8.dp))
        }

        // Zoomable map
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            ZoomableMapImage(
                locations = locations,
                isPro = state.isPro,
                bookmarkedIds = state.bookmarkedIds,
                selectedLocation = state.selectedLocation,
                onPinTap = { loc ->
                    if (loc.isPremium && !state.isPro) {
                        onLockedFeature()
                    } else {
                        viewModel.selectLocation(if (state.selectedLocation?.id == loc.id) null else loc)
                    }
                },
                onBookmark = viewModel::toggleBookmark
            )

            // Free-tier legend
            if (!state.isPro) {
                MapLegend(modifier = Modifier.align(Alignment.BottomStart).padding(12.dp))
            }
        }

        // Location detail card (pop up when selected)
        AnimatedVisibility(
            visible = state.selectedLocation != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut()
        ) {
            state.selectedLocation?.let { loc ->
                LocationDetailCard(
                    location = loc,
                    isBookmarked = loc.id in state.bookmarkedIds,
                    onBookmark = { viewModel.toggleBookmark(loc.id) },
                    onClose = { viewModel.selectLocation(null) }
                )
            }
        }
    }
}

@Composable
private fun ZoomableMapImage(
    locations: List<MapLocation>,
    isPro: Boolean,
    bookmarkedIds: Set<String>,
    selectedLocation: MapLocation?,
    onPinTap: (MapLocation) -> Unit,
    onBookmark: (String) -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A1520))
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(0.5f, 5f)
                    offset += pan
                }
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y
                )
        ) {
            // Map image — replace src with actual original map asset
            AsyncImage(
                model = null, // Replace with R.drawable.map_leonida or a URL
                contentDescription = "Leonida Game Map",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
                fallback = null
            )

            // Placeholder map art when no image
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF0A3040), Color(0xFF0A1520), Color(0xFF081520))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🗺️", fontSize = 64.sp)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Leonida • Vice City",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = CyanAccent
                    )
                    Text(
                        "Add map image asset to complete",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceMuted
                    )
                }
            }

            // Draw pins (Pro only, as overlay on map image)
            if (isPro) {
                locations.forEach { loc ->
                    MapPin(
                        location = loc,
                        isSelected = selectedLocation?.id == loc.id,
                        isBookmarked = loc.id in bookmarkedIds,
                        onTap = { onPinTap(loc) }
                    )
                }
            }
        }
    }
}

@Composable
private fun BoxScope.MapPin(
    location: MapLocation,
    isSelected: Boolean,
    isBookmarked: Boolean,
    onTap: () -> Unit
) {
    val pinColor = runCatching {
        Color(android.graphics.Color.parseColor(location.pinColor))
    }.getOrDefault(NeonPink)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .wrapContentSize(Alignment.TopStart)
            .offset(
                x = (location.x * 1000).dp - 12.dp,
                y = (location.y * 1000).dp - 12.dp
            )
            .size(24.dp)
            .clip(CircleShape)
            .background(if (isSelected) NeonPink else pinColor)
            .border(2.dp, if (isBookmarked) CoinGold else Color.Transparent, CircleShape)
            .clickable(onClick = onTap),
        contentAlignment = Alignment.Center
    ) {
        Text("📍", fontSize = 12.sp)
    }
}

@Composable
private fun MapLegend(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Surface.copy(alpha = 0.9f))
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Legend", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
            mapCategories.drop(1).forEach { cat ->
                val color = categoryColors[cat] ?: NeonPink
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
                    Text(
                        cat.replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun LocationDetailCard(
    location: MapLocation,
    isBookmarked: Boolean,
    onBookmark: () -> Unit,
    onClose: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        colors = CardDefaults.cardColors(containerColor = Surface)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    location.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = OnBackground
                )
                Row {
                    IconButton(onClick = onBookmark) {
                        Icon(
                            if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (isBookmarked) CoinGold else OnSurfaceMuted
                        )
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = OnSurfaceMuted)
                    }
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(SurfaceVariant)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    location.category.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = categoryColors[location.category] ?: NeonPink
                )
            }
            Spacer(Modifier.height(8.dp))
            if (location.description.isNotBlank()) {
                Text(
                    location.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurface
                )
            }
        }
    }
}

@Composable
private fun ScrollableRow(
    modifier: Modifier = Modifier,
    categories: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        categories.forEach { cat ->
            val isSelected = cat == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (isSelected) NeonPink else SurfaceVariant)
                    .clickable { onSelect(cat) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    cat.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) OnBackground else OnSurfaceMuted
                )
            }
        }
    }
}
