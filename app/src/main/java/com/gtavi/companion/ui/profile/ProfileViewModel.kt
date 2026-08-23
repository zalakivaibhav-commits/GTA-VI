package com.gtavi.companion.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.functions.FirebaseFunctions
import com.gtavi.companion.BuildConfig
import com.gtavi.companion.core.auth.AuthHelper
import com.gtavi.companion.core.data.model.Transaction
import com.gtavi.companion.core.data.model.User
import com.gtavi.companion.core.data.repository.TransactionRepository
import com.gtavi.companion.core.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

data class ProfileUiState(
    val user: User? = null,
    val transactions: List<Transaction> = emptyList(),
    val isDeleting: Boolean = false,
    val deleteError: String? = null,
    val isSignedOut: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val transactionRepository: TransactionRepository,
    private val authHelper: AuthHelper,
    private val firebaseAuth: FirebaseAuth,   // kept for real sign-out/delete
    private val functions: FirebaseFunctions
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        val uid = authHelper.currentUid
        if (uid != null) {
            viewModelScope.launch {
                userRepository.observeUserById(uid).collect { user ->
                    _uiState.update { it.copy(user = user) }
                }
            }
            viewModelScope.launch {
                transactionRepository.getUserTransactions(uid, 50).collect { txs ->
                    _uiState.update { it.copy(transactions = txs) }
                }
            }
        }
    }

    fun signOut() {
        if (BuildConfig.USE_FAKE_DATA) {
            _uiState.update { it.copy(isSignedOut = true) }
            return
        }
        firebaseAuth.signOut()
        _uiState.update { it.copy(isSignedOut = true) }
    }

    fun deleteAccount() {
        if (BuildConfig.USE_FAKE_DATA) {
            _uiState.update { it.copy(isSignedOut = true) }
            return
        }
        val uid = authHelper.currentUid ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true) }
            runCatching {
                functions.getHttpsCallable("deleteUserData").call(mapOf("uid" to uid)).await()
                firebaseAuth.currentUser?.delete()?.await()
                _uiState.update { it.copy(isDeleting = false, isSignedOut = true) }
            }.onFailure { e ->
                _uiState.update { it.copy(isDeleting = false, deleteError = "Delete failed: ${e.message}") }
            }
        }
    }

    fun clearDeleteError() { _uiState.update { it.copy(deleteError = null) } }
}
