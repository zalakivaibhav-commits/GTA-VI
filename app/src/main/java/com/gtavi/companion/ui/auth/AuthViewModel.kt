package com.gtavi.companion.ui.auth

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gtavi.companion.core.auth.AuthHelper
import com.gtavi.companion.core.auth.PhoneAuthEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class AuthStep {
    CHOOSE_METHOD,   // Initial: pick Google or Phone
    PHONE_INPUT,     // Enter phone number
    OTP_INPUT,       // Enter SMS OTP code
    LOADING,         // Waiting for auth result
    AUTHENTICATED    // Sign-in complete
}

data class AuthUiState(
    val step: AuthStep = AuthStep.CHOOSE_METHOD,
    val phoneNumber: String = "",
    val otpCode: String = "",
    val verificationId: String? = null,
    val error: String? = null,
    val isLoading: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authHelper: AuthHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    /** Whether the user is already authenticated (non-anonymous). */
    val isAuthenticated: Boolean
        get() = authHelper.currentUid != null && !authHelper.isAnonymous

    // ── Google Sign-In ────────────────────────────────────────────────────────

    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, step = AuthStep.LOADING) }
            authHelper.signInWithGoogle(idToken)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, step = AuthStep.AUTHENTICATED) }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            step = AuthStep.CHOOSE_METHOD,
                            error = "Google sign-in failed: ${e.message}"
                        )
                    }
                }
        }
    }

    // ── Phone Auth ────────────────────────────────────────────────────────────

    fun onPhoneNumberChanged(phone: String) {
        _uiState.update { it.copy(phoneNumber = phone, error = null) }
    }

    fun onOtpChanged(otp: String) {
        _uiState.update { it.copy(otpCode = otp, error = null) }
    }

    fun goToPhoneInput() {
        _uiState.update { it.copy(step = AuthStep.PHONE_INPUT, error = null) }
    }

    fun goBack() {
        _uiState.update {
            when (it.step) {
                AuthStep.OTP_INPUT -> it.copy(step = AuthStep.PHONE_INPUT, otpCode = "", error = null)
                AuthStep.PHONE_INPUT -> it.copy(step = AuthStep.CHOOSE_METHOD, phoneNumber = "", error = null)
                else -> it.copy(step = AuthStep.CHOOSE_METHOD, error = null)
            }
        }
    }

    fun sendVerificationCode(activity: Activity) {
        val phone = _uiState.value.phoneNumber.trim()
        if (phone.length < 10) {
            _uiState.update { it.copy(error = "Please enter a valid phone number") }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            authHelper.startPhoneVerification(phone, activity).collect { event ->
                when (event) {
                    is PhoneAuthEvent.CodeSent -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                step = AuthStep.OTP_INPUT,
                                verificationId = event.verificationId
                            )
                        }
                    }
                    is PhoneAuthEvent.AutoVerified -> {
                        // Auto-verified — sign in directly
                        _uiState.update { it.copy(isLoading = false, step = AuthStep.AUTHENTICATED) }
                    }
                    is PhoneAuthEvent.Error -> {
                        _uiState.update {
                            it.copy(isLoading = false, error = event.message)
                        }
                    }
                }
            }
        }
    }

    fun verifyOtp() {
        val verificationId = _uiState.value.verificationId
        val code = _uiState.value.otpCode.trim()

        if (verificationId == null) {
            _uiState.update { it.copy(error = "Verification ID missing. Please resend code.") }
            return
        }
        if (code.length != 6) {
            _uiState.update { it.copy(error = "Please enter the 6-digit code") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, step = AuthStep.LOADING) }
            authHelper.verifyPhoneCode(verificationId, code)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, step = AuthStep.AUTHENTICATED) }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            step = AuthStep.OTP_INPUT,
                            error = "Invalid code: ${e.message}"
                        )
                    }
                }
        }
    }

    // ── Skip (continue as guest) ──────────────────────────────────────────────

    fun skipAuth() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            authHelper.ensureSignedIn()
            _uiState.update { it.copy(isLoading = false, step = AuthStep.AUTHENTICATED) }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
