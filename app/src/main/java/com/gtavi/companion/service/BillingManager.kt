package com.gtavi.companion.service

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.functions.FirebaseFunctions
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

const val PRO_PRODUCT_ID = "pro_unlock"

sealed class BillingState {
    object Idle : BillingState()
    object Loading : BillingState()
    object PurchaseSuccess : BillingState()
    data class Error(val message: String) : BillingState()
    object AlreadyPro : BillingState()
}

@Singleton
class BillingManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val functions: FirebaseFunctions,
    private val auth: FirebaseAuth
) : PurchasesUpdatedListener {

    val _billingState = MutableStateFlow<BillingState>(BillingState.Idle)
    val billingState: StateFlow<BillingState> = _billingState.asStateFlow()

    private val billingClient: BillingClient = BillingClient.newBuilder(context)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()
        )
        .build()

    /** Called by ProViewModel in fake-data mode to instantly simulate a purchase. */
    fun simulatePurchaseSuccess() {
        _billingState.value = BillingState.PurchaseSuccess
    }

    fun startConnection(onReady: () -> Unit) {
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) onReady()
            }
            override fun onBillingServiceDisconnected() { /* retry handled by caller */ }
        })
    }

    suspend fun queryProductDetails(): ProductDetails? {
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(PRO_PRODUCT_ID)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                )
            ).build()
        val result = billingClient.queryProductDetails(params)
        return if (result.billingResult.responseCode == BillingClient.BillingResponseCode.OK)
            result.productDetailsList?.firstOrNull()
        else null
    }

    fun launchPurchaseFlow(activity: Activity, productDetails: ProductDetails) {
        _billingState.value = BillingState.Loading
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(
                listOf(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(productDetails)
                        .build()
                )
            ).build()
        billingClient.launchBillingFlow(activity, flowParams)
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: List<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> purchases?.forEach { purchase ->
                if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) handlePurchase(purchase)
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> _billingState.value = BillingState.Idle
            else -> _billingState.value = BillingState.Error("Purchase failed (${result.responseCode})")
        }
    }

    private val coroutineScope = kotlinx.coroutines.CoroutineScope(
        kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.IO
    )

    private fun handlePurchase(purchase: Purchase) {
        val uid = auth.currentUser?.uid ?: return
        coroutineScope.launch {
            runCatching {
                billingClient.acknowledgePurchase(
                    AcknowledgePurchaseParams.newBuilder().setPurchaseToken(purchase.purchaseToken).build()
                )
                functions.getHttpsCallable("unlockPro").call(
                    mapOf("uid" to uid, "purchaseToken" to purchase.purchaseToken)
                ).await()
                _billingState.value = BillingState.PurchaseSuccess
            }.onFailure {
                _billingState.value = BillingState.Error("Verification failed. Contact support.")
            }
        }
    }

    suspend fun restorePurchases(): Boolean {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP).build()
        val result = billingClient.queryPurchasesAsync(params)
        return if (result.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            val proFound = result.purchasesList.any { p ->
                PRO_PRODUCT_ID in p.products && p.purchaseState == Purchase.PurchaseState.PURCHASED
            }
            if (proFound) result.purchasesList.firstOrNull { PRO_PRODUCT_ID in it.products }?.let { handlePurchase(it) }
            proFound
        } else false
    }
}
