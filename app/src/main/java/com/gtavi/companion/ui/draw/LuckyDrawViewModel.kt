package com.gtavi.companion.ui.draw

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.functions.FirebaseFunctions
import com.gtavi.companion.BuildConfig
import com.gtavi.companion.core.auth.AuthHelper
import com.gtavi.companion.core.data.model.LuckyDraw
import com.gtavi.companion.core.data.model.User
import com.gtavi.companion.core.data.repository.LuckyDrawRepository
import com.gtavi.companion.core.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

data class LuckyDrawUiState(
    val draws: List<LuckyDraw> = emptyList(),
    val user: User? = null,
    val entryCountMap: Map<String, Int> = emptyMap(),
    val drawCountdownMap: Map<String, Long> = emptyMap(),
    val isLoading: Boolean = true,
    val toastMessage: String? = null
)

@HiltViewModel
class LuckyDrawViewModel @Inject constructor(
    private val drawRepository: LuckyDrawRepository,
    private val userRepository: UserRepository,
    private val functions: FirebaseFunctions,
    private val authHelper: AuthHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(LuckyDrawUiState())
    val uiState: StateFlow<LuckyDrawUiState> = _uiState.asStateFlow()

    init {
        observeDraws()
        observeUser()
        startCountdowns()
    }

    private fun observeDraws() {
        viewModelScope.launch {
            drawRepository.getActiveDraws().collect { draws ->
                _uiState.update { it.copy(draws = draws, isLoading = false) }
                val uid = authHelper.currentUid ?: return@collect
                val entryCounts = draws.associate { draw ->
                    draw.id to drawRepository.getUserEntryCount(uid, draw.id)
                }
                _uiState.update { it.copy(entryCountMap = entryCounts) }
            }
        }
    }

    private fun observeUser() {
        val uid = authHelper.currentUid ?: return
        viewModelScope.launch {
            userRepository.observeUserById(uid).collect { user ->
                _uiState.update { it.copy(user = user) }
            }
        }
    }

    private fun startCountdowns() {
        viewModelScope.launch {
            while (isActive) {
                val now = System.currentTimeMillis()
                val countdowns = _uiState.value.draws.associate { draw ->
                    val targetMs = draw.winnerAnnounceAt?.toDate()?.time ?: now
                    draw.id to (targetMs - now).coerceAtLeast(0L)
                }
                _uiState.update { it.copy(drawCountdownMap = countdowns) }
                delay(1000L)
            }
        }
    }

    fun enterDraw(draw: LuckyDraw, fullName: String = "", phoneNumber: String = "") {
        val user = _uiState.value.user ?: return
        if (user.coinBalance < draw.entryFeeCoins) {
            _uiState.update { it.copy(toastMessage = "Not enough coins! Earn more in Quiz Center.") }
            return
        }

        // Fake mode: simulate a successful entry locally and deduct coins
        if (BuildConfig.USE_FAKE_DATA) {
            val newCount = (_uiState.value.entryCountMap[draw.id] ?: 0) + 1
            val updatedUser = user.copy(coinBalance = (user.coinBalance - draw.entryFeeCoins).coerceAtLeast(0L))
            viewModelScope.launch {
                userRepository.createOrUpdateUser(updatedUser)
            }
            _uiState.update { state ->
                state.copy(
                    entryCountMap = state.entryCountMap + (draw.id to newCount),
                    toastMessage = "🎉 Entry confirmed for ${draw.title}! ${draw.entryFeeCoins} coins spent."
                )
            }
            return
        }

        val uid = authHelper.currentUid ?: return
        viewModelScope.launch {
            runCatching {
                val result = functions.getHttpsCallable("enterLuckyDraw")
                    .call(mapOf(
                        "uid" to uid,
                        "drawId" to draw.id,
                        "fullName" to fullName,
                        "phoneNumber" to phoneNumber
                    )).await()
                val data = result.data as? Map<*, *>
                if (data?.get("success") == true) {
                    val newCount = (_uiState.value.entryCountMap[draw.id] ?: 0) + 1
                    _uiState.update { state ->
                        state.copy(
                            entryCountMap = state.entryCountMap + (draw.id to newCount),
                            toastMessage = "🎉 Entry confirmed for ${draw.title}! ${draw.entryFeeCoins} coins spent."
                        )
                    }
                } else {
                    _uiState.update { it.copy(toastMessage = data?.get("message")?.toString() ?: "Entry failed") }
                }
            }.onFailure {
                _uiState.update { it.copy(toastMessage = "Entry failed. Try again.") }
            }
        }
    }

    fun clearToast() { _uiState.update { it.copy(toastMessage = null) } }
}
