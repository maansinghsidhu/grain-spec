package com.northfield.grainspec.data.billing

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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ProPlanId(val productId: String, val fallbackPrice: String, val isSubscription: Boolean) {
    MONTHLY("grainspec_pro_monthly", "$4.99 / mo", true),
    YEARLY("grainspec_pro_yearly", "$29.99 / yr", true),
    LIFETIME("grainspec_pro_lifetime", "$59.99", false),
}

data class ProOfferUi(
    val plan: ProPlanId,
    val formattedPrice: String,
    val isAvailableFromPlay: Boolean,
)

data class BillingEntitlementState(
    val isProPurchased: Boolean = false,
    val isProPreview: Boolean = false,
    val pendingPurchaseActive: Boolean = false,
    val isStoreConnected: Boolean = false,
    val isBusy: Boolean = false,
    val statusNotice: String? = null,
    val offers: List<ProOfferUi> = ProPlanId.entries.map {
        ProOfferUi(plan = it, formattedPrice = it.fallbackPrice, isAvailableFromPlay = false)
    },
) {
    val isEffectivePro: Boolean
        get() = isProPurchased || isProPreview
}

class PlayBillingRepository(
    context: Context,
    private val onSyncProPreviewPref: suspend (Boolean) -> Unit,
) : PurchasesUpdatedListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow(BillingEntitlementState())
    val state: StateFlow<BillingEntitlementState> = _state.asStateFlow()

    private val productDetailsMap = mutableMapOf<String, ProductDetails>()
    private val validProductIds = ProPlanId.entries.map { it.productId }.toSet()

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build(),
        )
        .build()

    fun connectAndQuery() {
        if (billingClient.isReady) {
            queryCatalogProducts(billingClient, productDetailsMap) { offers ->
                _state.update { it.copy(offers = offers) }
            }
            refreshPurchases(userTriggered = false)
            return
        }
        billingClient.startConnection(
            object : BillingClientStateListener {
                override fun onBillingSetupFinished(result: BillingResult) {
                    val ready = result.responseCode == BillingClient.BillingResponseCode.OK
                    _state.update { it.copy(isStoreConnected = ready) }
                    if (ready) {
                        queryCatalogProducts(billingClient, productDetailsMap) { offers ->
                            _state.update { it.copy(offers = offers) }
                        }
                        refreshPurchases(userTriggered = false)
                    }
                }

                override fun onBillingServiceDisconnected() {
                    _state.update { it.copy(isStoreConnected = false) }
                }
            },
        )
    }

    fun onResumeRefresh() {
        if (billingClient.isReady) {
            refreshPurchases(userTriggered = false)
        } else {
            connectAndQuery()
        }
    }

    fun setProPreview(enabled: Boolean) {
        _state.update { it.copy(isProPreview = enabled, statusNotice = null) }
        scope.launch { onSyncProPreviewPref(enabled) }
    }

    fun applyCachedPreviewFlag(enabled: Boolean) {
        _state.update { it.copy(isProPreview = enabled) }
    }

    fun restorePurchases() {
        _state.update { it.copy(isBusy = true, statusNotice = null) }
        if (!billingClient.isReady) {
            connectAndQuery()
            _state.update {
                it.copy(isBusy = false, statusNotice = "Google Play Billing unavailable offline.")
            }
            return
        }
        refreshPurchases(userTriggered = true)
    }

    fun launchPurchase(activity: Activity, plan: ProPlanId) {
        val details = productDetailsMap[plan.productId]
        if (!billingClient.isReady || details == null) {
            _state.update {
                it.copy(statusNotice = "Play Store catalog not ready yet. Use QA Pro Preview offline.")
            }
            return
        }

        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(details)
        if (plan.isSubscription) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) {
                _state.update { it.copy(statusNotice = "Subscription offer unavailable.") }
                return
            }
            productParams.setOfferToken(offerToken)
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams.build()))
            .build()
        billingClient.launchBillingFlow(activity, flowParams)
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                val (hasPurchased, hasPending) = evaluateAndAcknowledge(
                    billingClient,
                    purchases.orEmpty(),
                    validProductIds,
                )
                _state.update {
                    it.copy(
                        isProPurchased = hasPurchased || it.isProPurchased,
                        pendingPurchaseActive = hasPending,
                        isBusy = false,
                        statusNotice = when {
                            hasPurchased -> "GrainSpec Pro unlocked."
                            hasPending -> "Payment pending confirmation from Google Play."
                            else -> it.statusNotice
                        },
                    )
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(isBusy = false, statusNotice = "Purchase canceled.") }
            }
            else -> {
                _state.update {
                    it.copy(
                        isBusy = false,
                        statusNotice = result.debugMessage.ifBlank { "Billing status ${result.responseCode}" },
                    )
                }
            }
        }
    }

    private fun refreshPurchases(userTriggered: Boolean) {
        var foundPurchased = false
        var foundPending = false
        var completedCalls = 0
        val onQueryDone: (BillingResult, List<Purchase>) -> Unit = { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val evaluation = evaluateAndAcknowledge(billingClient, purchases, validProductIds)
                foundPurchased = foundPurchased || evaluation.first
                foundPending = foundPending || evaluation.second
            }
            completedCalls += 1
            if (completedCalls == 2) {
                _state.update {
                    it.copy(
                        isProPurchased = foundPurchased,
                        pendingPurchaseActive = foundPending,
                        isBusy = false,
                        statusNotice = if (userTriggered && !foundPurchased && !foundPending) {
                            "No active GrainSpec Pro purchases found."
                        } else {
                            it.statusNotice
                        },
                    )
                }
            }
        }

        val subsParams = QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build()
        val inAppParams = QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()
        billingClient.queryPurchasesAsync(subsParams, onQueryDone)
        billingClient.queryPurchasesAsync(inAppParams, onQueryDone)
    }

    fun release() {
        if (billingClient.isReady) {
            billingClient.endConnection()
        }
    }
}

private fun queryCatalogProducts(
    billingClient: BillingClient,
    productDetailsMap: MutableMap<String, ProductDetails>,
    onOffersUpdated: (List<ProOfferUi>) -> Unit,
) {
    listOf(BillingClient.ProductType.SUBS, BillingClient.ProductType.INAPP).forEach { productType ->
        val ids = ProPlanId.entries
            .filter {
                (productType == BillingClient.ProductType.SUBS && it.isSubscription) ||
                    (productType == BillingClient.ProductType.INAPP && !it.isSubscription)
            }
            .map {
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(it.productId)
                    .setProductType(productType)
                    .build()
            }
        if (ids.isNotEmpty()) {
            val params = QueryProductDetailsParams.newBuilder().setProductList(ids).build()
            billingClient.queryProductDetailsAsync(params) { result, queryResult ->
                if (result.responseCode != BillingClient.BillingResponseCode.OK) return@queryProductDetailsAsync
                queryResult.productDetailsList.forEach { productDetailsMap[it.productId] = it }
                val updatedOffers = ProPlanId.entries.map { plan ->
                    val details = productDetailsMap[plan.productId]
                    val livePrice = if (plan.isSubscription) {
                        details?.subscriptionOfferDetails?.firstOrNull()
                            ?.pricingPhases?.pricingPhaseList?.firstOrNull()?.formattedPrice
                    } else {
                        details?.oneTimePurchaseOfferDetails?.formattedPrice
                    }
                    ProOfferUi(plan, livePrice ?: plan.fallbackPrice, details != null)
                }
                onOffersUpdated(updatedOffers)
            }
        }
    }
}

private fun evaluateAndAcknowledge(
    billingClient: BillingClient,
    purchases: List<Purchase>,
    validProductIds: Set<String>,
): Pair<Boolean, Boolean> {
    var purchased = false
    var pending = false
    purchases
        .filter { purchase -> purchase.products.any { it in validProductIds } }
        .forEach { purchase ->
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PENDING -> pending = true
                Purchase.PurchaseState.PURCHASED -> {
                    purchased = true
                    if (!purchase.isAcknowledged) {
                        val ack = AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken)
                            .build()
                        billingClient.acknowledgePurchase(ack) { }
                    }
                }
            }
        }
    return purchased to pending
}
