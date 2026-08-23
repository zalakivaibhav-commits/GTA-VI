package com.gtavi.companion.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gtavi.companion.core.data.local.LocalPrefsDataStore
import com.gtavi.companion.core.data.model.NewsPost
import com.gtavi.companion.core.data.repository.NewsRepository
import com.gtavi.companion.core.data.repository.RemoteConfigRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.util.concurrent.TimeUnit
import javax.inject.Inject

const val GTA_VI_RELEASE_TARGET_MILLIS = 1795046400000L // November 19, 2026 00:00:00 UTC

data class HomeUiState(
    val newsPosts: List<NewsPost> = emptyList(),
    val isNewsLoading: Boolean = true,
    val countdownMillis: Long = (GTA_VI_RELEASE_TARGET_MILLIS - System.currentTimeMillis()).coerceAtLeast(0L),
    val showDailyModal: Boolean = false,
    val dailyRewardItems: List<String> = emptyList(),
    val releaseTargetMillis: Long = GTA_VI_RELEASE_TARGET_MILLIS
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val newsRepository: NewsRepository,
    private val remoteConfigRepository: RemoteConfigRepository,
    private val localPrefs: LocalPrefsDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadNews()
        loadRemoteConfig()
        startCountdown()
        checkDailyModal()
    }

    private fun loadNews() {
        viewModelScope.launch {
            newsRepository.getLatestNews(8).collect { posts ->
                _uiState.update { it.copy(newsPosts = posts, isNewsLoading = false) }
            }
        }
    }

    private fun loadRemoteConfig() {
        viewModelScope.launch {
            runCatching { remoteConfigRepository.fetchAndActivate() }
            val targetMillis = remoteConfigRepository.getReleaseTimestampMillis()
            val items = remoteConfigRepository.getDailyRewardItems()
            _uiState.update { it.copy(releaseTargetMillis = targetMillis, dailyRewardItems = items) }
        }
    }

    var countdownJob: Job? = null
        private set

    fun startCountdown() {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            while (isActive) {
                val targetMillis = _uiState.value.releaseTargetMillis
                if (targetMillis > 0) {
                    val remaining = (targetMillis - System.currentTimeMillis()).coerceAtLeast(0L)
                    _uiState.update { it.copy(countdownMillis = remaining) }
                }
                delay(1000L)
            }
        }
    }

    private fun checkDailyModal() {
        viewModelScope.launch {
            localPrefs.isDailyModalShownToday.first().let { alreadyShown ->
                if (!alreadyShown) {
                    _uiState.update { it.copy(showDailyModal = true) }
                }
            }
        }
    }

    fun dismissDailyModal(dontShowAgain: Boolean) {
        viewModelScope.launch {
            if (dontShowAgain) {
                localPrefs.markDailyModalShownToday()
            }
            _uiState.update { it.copy(showDailyModal = false) }
        }
    }
}

fun Long.toCountdownParts(): CountdownParts {
    val days = TimeUnit.MILLISECONDS.toDays(this)
    val hours = TimeUnit.MILLISECONDS.toHours(this) % 24
    val minutes = TimeUnit.MILLISECONDS.toMinutes(this) % 60
    val seconds = TimeUnit.MILLISECONDS.toSeconds(this) % 60
    return CountdownParts(days, hours, minutes, seconds)
}

data class CountdownParts(val days: Long, val hours: Long, val minutes: Long, val seconds: Long)
