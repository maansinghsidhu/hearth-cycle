package com.northfield.hearthcycle.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.hearthcycle.domain.model.AppTier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class BillingPlanUi(
    val productId: String,
    val isSubscription: Boolean,
    val formattedPrice: String,
    val isBestValue: Boolean = false,
)

data class BillingUiState(
    val isPlayStoreConnected: Boolean = false,
    val hasPlayProEntitlement: Boolean = false,
    val hasPendingPurchase: Boolean = false,
    val statusMessage: String? = null,
    val plans: List<BillingPlanUi> = defaultPlans(),
) {
    companion object {
        const val SKU_MONTHLY = "hearthcycle_pro_monthly"
        const val SKU_YEARLY = "hearthcycle_pro_yearly"
        const val SKU_LIFETIME = "hearthcycle_pro_lifetime"

        fun defaultPlans(): List<BillingPlanUi> =
            listOf(
                BillingPlanUi(SKU_MONTHLY, isSubscription = true, formattedPrice = "$3.99/mo"),
                BillingPlanUi(SKU_YEARLY, isSubscription = true, formattedPrice = "$27.99/yr", isBestValue = true),
                BillingPlanUi(SKU_LIFETIME, isSubscription = false, formattedPrice = "$54.99"),
            )
    }
}

class BillingRepository(
    context: Context,
) : PurchasesUpdatedListener {
    private val appContext = context.applicationContext
    private val _state = MutableStateFlow(BillingUiState())
    val state: StateFlow<BillingUiState> = _state.asStateFlow()

    private val productDetailsMap = mutableMapOf<String, ProductDetails>()

    private val billingClient: BillingClient =
        BillingClient.newBuilder(appContext)
            .setListener(this)
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder()
                    .enableOneTimeProducts()
                    .enablePrepaidPlans()
                    .build(),
            )
            .build()

    fun connectAndRefresh() {
        if (billingClient.isReady) {
            queryCatalogAndPurchases()
            return
        }
        billingClient.startConnection(
            object : BillingClientStateListener {
                override fun onBillingSetupFinished(result: BillingResult) {
                    if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                        _state.update { it.copy(isPlayStoreConnected = true, statusMessage = null) }
                        queryCatalogAndPurchases()
                    } else {
                        _state.update {
                            it.copy(
                                isPlayStoreConnected = false,
                                statusMessage = result.debugMessage.takeIf { msg -> msg.isNotBlank() },
                            )
                        }
                    }
                }

                override fun onBillingServiceDisconnected() {
                    _state.update { it.copy(isPlayStoreConnected = false) }
                }
            },
        )
    }

    fun reconcileOnResume() {
        if (billingClient.isReady) {
            queryActivePurchases()
        } else {
            connectAndRefresh()
        }
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            connectAndRefresh()
        } else {
            queryActivePurchases(userInitiatedRestore = true)
        }
    }

    fun close() {
        runCatching { billingClient.endConnection() }
    }

    fun launchPurchase(
        activity: Activity,
        productId: String,
    ) {
        val details = productDetailsMap[productId]
        if (details == null || !billingClient.isReady) {
            _state.update {
                it.copy(statusMessage = "Play Store catalog unavailable offline. Use Pro Preview in Settings to test Pro.")
            }
            return
        }
        val productParamsBuilder =
            BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(details)
        if (details.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken != null) {
                productParamsBuilder.setOfferToken(offerToken)
            }
        }
        val flowParams =
            BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
                .build()
        val flowResult = billingClient.launchBillingFlow(activity, flowParams)
        if (flowResult.responseCode != BillingClient.BillingResponseCode.OK) {
            _state.update {
                it.copy(statusMessage = flowResult.debugMessage.ifBlank { "Unable to open Google Play checkout" })
            }
        }
    }

    override fun onPurchasesUpdated(
        result: BillingResult,
        purchases: MutableList<Purchase>?,
    ) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases != null) {
                    handlePurchases(purchases)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusMessage = null) }
            }
            else -> {
                _state.update {
                    it.copy(statusMessage = result.debugMessage.ifBlank { "Purchase error (${result.responseCode})" })
                }
            }
        }
    }

    private fun queryCatalogAndPurchases() {
        val subsProducts =
            listOf(BillingUiState.SKU_MONTHLY, BillingUiState.SKU_YEARLY).map { id ->
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(id)
                    .setProductType(BillingClient.ProductType.SUBS)
                    .build()
            }
        val inAppProducts =
            listOf(
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(BillingUiState.SKU_LIFETIME)
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build(),
            )

        billingClient.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder().setProductList(subsProducts).build(),
        ) { billingResult, productDetailsResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                productDetailsResult.productDetailsList.forEach { pd ->
                    productDetailsMap[pd.productId] = pd
                }
                refreshFormattedPlans()
            }
        }

        billingClient.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder().setProductList(inAppProducts).build(),
        ) { billingResult, productDetailsResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                productDetailsResult.productDetailsList.forEach { pd ->
                    productDetailsMap[pd.productId] = pd
                }
                refreshFormattedPlans()
            }
        }

        queryActivePurchases()
    }

    private fun refreshFormattedPlans() {
        val updated =
            BillingUiState.defaultPlans().map { plan ->
                val details = productDetailsMap[plan.productId] ?: return@map plan
                val price =
                    if (plan.isSubscription) {
                        details.subscriptionOfferDetails?.firstOrNull()
                            ?.pricingPhases?.pricingPhaseList?.firstOrNull()?.formattedPrice
                    } else {
                        details.oneTimePurchaseOfferDetails?.formattedPrice
                    }
                if (price.isNullOrBlank()) plan else plan.copy(formattedPrice = price)
            }
        _state.update { it.copy(plans = updated) }
    }

    private fun queryActivePurchases(userInitiatedRestore: Boolean = false) {
        val ownedPro = mutableSetOf<String>()
        var pendingSeen = false

        fun finishCheck() {
            val restoreMsg =
                when {
                    pendingSeen -> "Purchase pending confirmation from Google Play"
                    userInitiatedRestore && ownedPro.isEmpty() -> "No active Google Play Pro purchases found"
                    else -> null
                }
            _state.update {
                it.copy(
                    hasPlayProEntitlement = ownedPro.isNotEmpty(),
                    hasPendingPurchase = pendingSeen,
                    statusMessage = restoreMsg ?: it.statusMessage,
                )
            }
        }

        billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build(),
        ) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                purchases.forEach { purchase ->
                    when (purchase.purchaseState) {
                        Purchase.PurchaseState.PURCHASED -> {
                            acknowledgeIfNeeded(purchase)
                            ownedPro.addAll(purchase.products)
                        }
                        Purchase.PurchaseState.PENDING -> pendingSeen = true
                    }
                }
            }
            billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build(),
            ) { inAppResult, inAppPurchases ->
                if (inAppResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    inAppPurchases.forEach { purchase ->
                        when (purchase.purchaseState) {
                            Purchase.PurchaseState.PURCHASED -> {
                                acknowledgeIfNeeded(purchase)
                                ownedPro.addAll(purchase.products)
                            }
                            Purchase.PurchaseState.PENDING -> pendingSeen = true
                        }
                    }
                }
                finishCheck()
            }
        }
    }

    private fun handlePurchases(purchases: List<Purchase>) {
        var unlocked = false
        var pending = false
        purchases.forEach { purchase ->
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    acknowledgeIfNeeded(purchase)
                    unlocked = true
                }
                Purchase.PurchaseState.PENDING -> {
                    pending = true
                }
            }
        }
        _state.update {
            it.copy(
                hasPlayProEntitlement = it.hasPlayProEntitlement || unlocked,
                hasPendingPurchase = pending,
                statusMessage = if (pending) "Purchase pending confirmation from Google Play" else null,
            )
        }
    }

    private fun acknowledgeIfNeeded(purchase: Purchase) {
        if (!purchase.isAcknowledged) {
            val params =
                AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()
            billingClient.acknowledgePurchase(params) { ackResult ->
                if (ackResult.responseCode != BillingClient.BillingResponseCode.OK) {
                    _state.update {
                        it.copy(statusMessage = ackResult.debugMessage.ifBlank { "Purchase confirmation pending" })
                    }
                }
            }
        }
    }

    companion object {
        fun resolveEffectiveTier(
            hasPlayProEntitlement: Boolean,
            debugProPreview: Boolean,
        ): AppTier = if (hasPlayProEntitlement || debugProPreview) AppTier.PRO else AppTier.FREE
    }
}
