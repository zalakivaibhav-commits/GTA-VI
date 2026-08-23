package com.gtavi.companion.ui.news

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
import androidx.compose.ui.layout.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import coil.compose.AsyncImage
import com.gtavi.companion.core.data.model.NewsPost
import com.gtavi.companion.core.data.repository.NewsRepository
import com.gtavi.companion.ui.components.ShimmerBox
import com.gtavi.companion.ui.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

// ── ViewModel ─────────────────────────────────────────────────────────────────

@HiltViewModel
class NewsDetailViewModel @Inject constructor(
    private val newsRepository: NewsRepository
) : ViewModel() {

    private val _post = MutableStateFlow<NewsPost?>(null)
    val post: StateFlow<NewsPost?> = _post.asStateFlow()

    fun loadPost(newsId: String) {
        viewModelScope.launch {
            _post.value = newsRepository.getNewsById(newsId)
        }
    }
}

// ── Screen ─────────────────────────────────────────────────────────────────────

@Composable
fun NewsDetailScreen(
    newsId: String,
    onBack: () -> Unit,
    viewModel: NewsDetailViewModel = hiltViewModel()
) {
    val post by viewModel.post.collectAsStateWithLifecycle()

    LaunchedEffect(newsId) {
        viewModel.loadPost(newsId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
    ) {
        // Back button
        IconButton(
            onClick = onBack,
            modifier = Modifier.padding(8.dp)
        ) {
            Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = OnBackground)
        }

        if (post == null) {
            Box(modifier = Modifier.fillMaxSize().padding(top = 100.dp), contentAlignment = Alignment.TopCenter) {
                CircularProgressIndicator(color = NeonPink)
            }
        } else {
            val article = post!!

            // Hero image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
            ) {
                AsyncImage(
                    model = article.imageUrl.ifBlank { null },
                    contentDescription = article.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Gradient overlay at bottom
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .height(100.dp)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Background)))
                )
                if (article.imageUrl.isBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(listOf(Color(0xFF0A1520), Color(0xFF1A2840)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("📰", fontSize = 64.sp)
                    }
                }
            }

            // Category tag
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(NeonPink.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        article.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonPink
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    article.title,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = OnBackground
                )
                Spacer(Modifier.height(8.dp))
                article.publishedAt?.toDate()?.let { date ->
                    Text(
                        SimpleDateFormat("MMMM d, yyyy", Locale.getDefault()).format(date),
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceMuted
                    )
                }
                Spacer(Modifier.height(16.dp))
                // Body with neon divider separator
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(
                            Brush.horizontalGradient(listOf(NeonPink, Color.Transparent))
                        )
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    article.body,
                    style = MaterialTheme.typography.bodyLarge,
                    color = OnSurface,
                    lineHeight = 28.sp
                )
                Spacer(Modifier.height(40.dp))
            }
        }
    }
}
