package com.gtavi.companion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gtavi.companion.core.auth.AuthHelper
import com.gtavi.companion.core.data.local.LocalPrefsDataStore
import com.gtavi.companion.core.data.repository.NotificationRepository
import com.gtavi.companion.core.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MainUiState(
    val username: String = "Agent",
    val coinBalance: Long = 0L,
    val unreadNotifCount: Int = 0,
    val isSignedIn: Boolean = false
)

@HiltViewModel
class MainViewModel @Inject constructor(
    private val authHelper: AuthHelper,
    private val userRepository: UserRepository,
    private val notificationRepository: NotificationRepository,
    private val localPrefs: LocalPrefsDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        val uid = authHelper.currentUid
        if (uid != null) {
            observeUser(uid)
            observeNotifications(uid)
        }
    }

    fun ensureSignedIn() {
        viewModelScope.launch {
            val uid = authHelper.ensureSignedIn() ?: return@launch
            observeUser(uid)
            observeNotifications(uid)
        }
    }

    private fun observeUser(uid: String) {
        viewModelScope.launch {
            userRepository.observeUserById(uid).collect { user ->
                if (user != null) {
                    _uiState.update { state ->
                        state.copy(
                            username = user.displayName.ifBlank { "Agent" },
                            coinBalance = user.coinBalance,
                            isSignedIn = true
                        )
                    }
                    localPrefs.setCachedUsername(user.displayName)
                    localPrefs.setCachedCoinBalance(user.coinBalance)
                    localPrefs.setProCached(user.isPro)
                }
            }
        }
    }

    private fun observeNotifications(uid: String) {
        viewModelScope.launch {
            notificationRepository.getNotifications(uid).collect { notifs ->
                _uiState.update { state ->
                    state.copy(unreadNotifCount = notifs.count { !it.isRead })
                }
            }
        }
    }
}
