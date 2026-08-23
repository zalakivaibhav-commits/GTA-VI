package com.gtavi.companion.ui.earn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.functions.FirebaseFunctions
import com.gtavi.companion.BuildConfig
import com.gtavi.companion.core.auth.AuthHelper
import com.gtavi.companion.core.data.model.QuizQuestion
import com.gtavi.companion.core.data.repository.QuizRepository
import com.gtavi.companion.core.data.repository.RemoteConfigRepository
import com.gtavi.companion.core.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.time.LocalDate
import javax.inject.Inject

// ── Earn Coins (hub) VM ──────────────────────────────────────────────────────

data class EarnUiState(
    val coinBalance: Long = 0L,
    val dailyStreak: Int = 0,
    val streakBadge: String = "No Badge Yet",
    val quizCompletedToday: Boolean = false,
    val telegramClaimed: Boolean = false,
    val adWatchCountToday: Int = 0,
    val maxAdsPerDay: Int = 5,
    val isLoading: Boolean = true
)

@HiltViewModel
class EarnViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val remoteConfigRepository: RemoteConfigRepository,
    private val authHelper: AuthHelper,
    private val functions: FirebaseFunctions
) : ViewModel() {

    private val _uiState = MutableStateFlow(EarnUiState())
    val uiState: StateFlow<EarnUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<EarnEvent>()
    val events: SharedFlow<EarnEvent> = _events.asSharedFlow()

    init {
        observeUser()
    }

    private fun observeUser() {
        val uid = authHelper.currentUid ?: return
        viewModelScope.launch {
            userRepository.observeUserById(uid).collect { user ->
                if (user != null) {
                    val today = LocalDate.now().toString()
                    _uiState.update { state ->
                        state.copy(
                            coinBalance = user.coinBalance,
                            dailyStreak = user.dailyStreak,
                            streakBadge = streakBadgeFor(user.dailyStreak),
                            quizCompletedToday = user.lastQuizDate == today,
                            telegramClaimed = user.telegramClaimed,
                            adWatchCountToday = if (user.adWatchDate == today) user.adWatchCountToday else 0,
                            maxAdsPerDay = remoteConfigRepository.getMaxAdsPerDay(),
                            isLoading = false
                        )
                    }
                }
            }
        }
    }

    fun onAdWatchCompleted() {
        // Fake mode: instantly simulate a successful ad reward
        if (BuildConfig.USE_FAKE_DATA) {
            _uiState.update { it.copy(adWatchCountToday = it.adWatchCountToday + 1) }
            viewModelScope.launch { _events.emit(EarnEvent.ShowToast("🪙 +50 coins! (simulated)")) }
            return
        }
        val uid = authHelper.currentUid ?: return
        viewModelScope.launch {
            runCatching {
                val result = functions.getHttpsCallable("awardAdCoins")
                    .call(mapOf("uid" to uid)).await()
                val data = result.data as? Map<*, *>
                if (data?.get("success") == true) {
                    _events.emit(EarnEvent.ShowToast("🪙 Coins earned!"))
                } else {
                    _events.emit(EarnEvent.ShowToast(data?.get("message")?.toString() ?: "Try again later"))
                }
            }.onFailure {
                _events.emit(EarnEvent.ShowToast("Ad reward failed. Try again."))
            }
        }
    }

    fun onClaimTelegram() {
        // Fake mode: instantly simulate a successful Telegram claim
        if (BuildConfig.USE_FAKE_DATA) {
            viewModelScope.launch { _events.emit(EarnEvent.ShowToast("🎉 1,000 coins added! (simulated)")) }
            return
        }
        val uid = authHelper.currentUid ?: return
        viewModelScope.launch {
            runCatching {
                val result = functions.getHttpsCallable("claimTelegramReward")
                    .call(mapOf("uid" to uid)).await()
                val data = result.data as? Map<*, *>
                if (data?.get("success") == true) {
                    _events.emit(EarnEvent.ShowToast("🎉 1,000 coins added!"))
                } else {
                    _events.emit(EarnEvent.ShowToast(data?.get("message")?.toString() ?: "Already claimed"))
                }
            }.onFailure {
                _events.emit(EarnEvent.ShowToast("Claim failed. Try again."))
            }
        }
    }

    private fun streakBadgeFor(streak: Int) = when {
        streak >= 30 -> "🏆 Gold"
        streak >= 14 -> "🥈 Silver"
        streak >= 7  -> "🥉 Bronze"
        else -> "No Badge Yet"
    }
}

sealed class EarnEvent {
    data class ShowToast(val message: String) : EarnEvent()
}

// ── Quiz VM ─────────────────────────────────────────────────────────────────

enum class QuizPhase { LOADING, ANSWERING, ANSWERED, COMPLETE }

data class QuizUiState(
    val phase: QuizPhase = QuizPhase.LOADING,
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedAnswer: Int? = null,
    val score: Int = 0,
    val coinsEarned: Int = 0,
    val coinPerCorrect: Int = 10,
    val errorMessage: String? = null
)

@HiltViewModel
class QuizViewModel @Inject constructor(
    private val quizRepository: QuizRepository,
    private val remoteConfigRepository: RemoteConfigRepository,
    private val functions: FirebaseFunctions,
    private val authHelper: AuthHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    init { loadQuestions() }

    private fun loadQuestions() {
        viewModelScope.launch {
            runCatching {
                val today = LocalDate.now().toString()
                val questions = quizRepository.getDailyQuestions(today, 10)
                val coinPerCorrect = remoteConfigRepository.getCoinPerCorrectAnswer()
                _uiState.update {
                    it.copy(phase = QuizPhase.ANSWERING, questions = questions, coinPerCorrect = coinPerCorrect)
                }
            }.onFailure { e ->
                _uiState.update { it.copy(errorMessage = "Failed to load questions: ${e.message}") }
            }
        }
    }

    fun selectAnswer(index: Int) {
        val state = _uiState.value
        if (state.phase != QuizPhase.ANSWERING || state.selectedAnswer != null) return
        val question = state.questions.getOrNull(state.currentIndex) ?: return
        val isCorrect = index == question.correctIndex
        _uiState.update {
            it.copy(
                phase = QuizPhase.ANSWERED,
                selectedAnswer = index,
                score = if (isCorrect) it.score + 1 else it.score,
                coinsEarned = if (isCorrect) it.coinsEarned + it.coinPerCorrect else it.coinsEarned
            )
        }
    }

    fun nextQuestion() {
        val state = _uiState.value
        val nextIndex = state.currentIndex + 1
        if (nextIndex >= state.questions.size) {
            completeQuiz()
        } else {
            _uiState.update { it.copy(phase = QuizPhase.ANSWERING, currentIndex = nextIndex, selectedAnswer = null) }
        }
    }

    private fun completeQuiz() {
        val state = _uiState.value
        // Only call Cloud Function in real mode
        if (!BuildConfig.USE_FAKE_DATA) {
            viewModelScope.launch {
                val uid = authHelper.currentUid ?: return@launch
                runCatching {
                    functions.getHttpsCallable("awardQuizCoins").call(
                        mapOf("uid" to uid, "score" to state.score, "date" to LocalDate.now().toString())
                    ).await()
                }
            }
        }
        _uiState.update { it.copy(phase = QuizPhase.COMPLETE) }
    }
}
