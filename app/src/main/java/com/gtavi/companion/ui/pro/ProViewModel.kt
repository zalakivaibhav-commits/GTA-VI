package com.gtavi.companion.ui.pro

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.billingclient.api.ProductDetails
import com.gtavi.companion.BuildConfig
import com.gtavi.companion.service.BillingManager
import com.gtavi.companion.service.BillingState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProUiState(
    val billingState: BillingState = BillingState.Idle,
    val productDetails: ProductDetails? = null,
    val isRestoring: Boolean = false,
    val restoreResult: String? = null
)

@HiltViewModel
class ProViewModel @Inject constructor(
    private val billingManager: BillingManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProUiState())
    val uiState: StateFlow<ProUiState> = _uiState.asStateFlow()

    init {
        observeBillingState()
        if (!BuildConfig.USE_FAKE_DATA) connectAndLoadProduct()
    }

    private fun observeBillingState() {
        viewModelScope.launch {
            billingManager.billingState.collect { state ->
                _uiState.update { it.copy(billingState = state) }
            }
        }
    }

    private fun connectAndLoadProduct() {
        billingManager.startConnection {
            viewModelScope.launch {
                val product = billingManager.queryProductDetails()
                _uiState.update { it.copy(productDetails = product) }
            }
        }
    }

    fun purchase(activity: Activity) {
        if (BuildConfig.USE_FAKE_DATA) {
            // Simulate an instant successful purchase for UI preview
            billingManager.simulatePurchaseSuccess()
            return
        }
        val product = _uiState.value.productDetails ?: return
        billingManager.launchPurchaseFlow(activity, product)
    }

    fun restorePurchases() {
        if (BuildConfig.USE_FAKE_DATA) {
            _uiState.update { it.copy(restoreResult = "No previous purchase found (demo mode).") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isRestoring = true) }
            val found = billingManager.restorePurchases()
            _uiState.update {
                it.copy(
                    isRestoring = false,
                    restoreResult = if (found) "Pro unlocked! ✅" else "No previous purchase found."
                )
            }
        }
    }

    fun clearRestoreResult() { _uiState.update { it.copy(restoreResult = null) } }
}
