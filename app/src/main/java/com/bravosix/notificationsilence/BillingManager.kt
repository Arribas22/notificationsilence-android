package com.bravosix.notificationsilence

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Gestiona la compra única del plan Pro.
 *
 * Uso:
 *   1. Llama a [connect] al iniciar la actividad.
 *   2. Observa [isPremium] para mostrar / ocultar anuncios y funciones.
 *   3. Llama a [launchBillingFlow] para iniciar la compra.
 *   4. Llama a [disconnect] al destruir la actividad.
 *
 * ID del producto: "notification_silence_premium"
 * (crearlo en Google Play Console → Productos de pago único)
 */
class BillingManager(private val context: Context) {

    companion object {
        const val PRODUCT_ID = "notification_silence_premium"
        const val REWARDED_HOURS_PER_AD = 4
        const val MAX_REWARDED_ADS_PER_DAY = 3
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val prefs = Prefs(context)

    private val _isPurchased = MutableStateFlow(false)
    private val _tempPremiumUntil = MutableStateFlow(0L)
    private val _rewardedCountToday = MutableStateFlow(0)
    private val _isPremium = MutableStateFlow(false)
    val isPremium: StateFlow<Boolean> = _isPremium
    val isPurchased: StateFlow<Boolean> = _isPurchased
    val tempPremiumUntil: StateFlow<Long> = _tempPremiumUntil
    val rewardedCountToday: StateFlow<Int> = _rewardedCountToday

    private var productDetails: ProductDetails? = null

    private val purchasesUpdatedListener = PurchasesUpdatedListener { result, purchases ->
        if (result.responseCode == BillingClient.BillingResponseCode.OK) {
            purchases?.forEach { handlePurchase(it) }
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(context)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases()
        .build()

    fun connect() {
        scope.launch {
            prefs.isPremium.collect {
                _isPurchased.value = it
                refreshPremiumState()
            }
        }
        scope.launch {
            prefs.tempPremiumUntil.collect {
                _tempPremiumUntil.value = it
                refreshPremiumState()
            }
        }
        scope.launch {
            prefs.rewardedCountToday.collect {
                _rewardedCountToday.value = it
            }
        }
        scope.launch {
            while (true) {
                refreshPremiumState()
                delay(30_000)
            }
        }

        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    queryProductDetails()
                    queryExistingPurchases()
                }
            }
            override fun onBillingServiceDisconnected() { /* reconectar si es necesario */ }
        })
    }

    fun disconnect() {
        billingClient.endConnection()
        scope.cancel()
    }

    private fun queryProductDetails() {
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(PRODUCT_ID)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                )
            ).build()

        billingClient.queryProductDetailsAsync(params) { _, productDetailsList ->
            productDetails = productDetailsList.firstOrNull()
        }
    }

    private fun queryExistingPurchases() {
        scope.launch {
            val result = billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder()
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build()
            )
            result.purchasesList.forEach { handlePurchase(it) }
        }
    }

    fun launchBillingFlow(activity: Activity) {
        val details = productDetails ?: return
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(
                listOf(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(details)
                        .build()
                )
            ).build()
        billingClient.launchBillingFlow(activity, flowParams)
    }

    private fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            scope.launch {
                prefs.setIsPremium(true)
            }
            if (!purchase.isAcknowledged) {
                val params = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()
                billingClient.acknowledgePurchase(params) {}
            }
        }
    }

    suspend fun grantRewardedPremium(): RewardGrantResult =
        prefs.grantTempPremiumByReward(REWARDED_HOURS_PER_AD, MAX_REWARDED_ADS_PER_DAY)

    fun canWatchRewardedNow(): Boolean =
        _rewardedCountToday.value < MAX_REWARDED_ADS_PER_DAY

    private fun refreshPremiumState() {
        val now = System.currentTimeMillis()
        _isPremium.value = _isPurchased.value || _tempPremiumUntil.value > now
    }

    fun restorePurchases() = queryExistingPurchases()
}
