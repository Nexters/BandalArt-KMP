/*
 * Copyright 2027 easyhooon
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.nexters.bandalart.billing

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
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.acknowledgePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import io.github.aakira.napier.Napier
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal data class PlayBillingProduct(
    val productId: String,
    val formattedPrice: String?,
)

internal enum class PlayBillingPurchaseState {
    PURCHASED,
    PENDING,
    UNSPECIFIED,
}

internal data class PlayBillingPurchase(
    val productIds: List<String>,
    val purchaseToken: String,
    val state: PlayBillingPurchaseState,
    val isAcknowledged: Boolean,
)

internal enum class PlayBillingResponseCode {
    OK,
    USER_CANCELED,
    ITEM_ALREADY_OWNED,
    ERROR,
}

internal data class PlayBillingPurchaseUpdate(
    val responseCode: PlayBillingResponseCode,
    val purchases: List<PlayBillingPurchase>,
)

internal data class PlayBillingQueryPurchasesResult(
    val isSuccess: Boolean,
    val purchases: List<PlayBillingPurchase>,
)

internal interface PlayBillingClientAdapter {
    fun setPurchasesUpdatedListener(listener: (PlayBillingPurchaseUpdate) -> Unit)

    suspend fun queryOneTimeProduct(productId: String): PlayBillingProduct?

    suspend fun queryInAppPurchases(): PlayBillingQueryPurchasesResult

    fun launchBillingFlow(
        activity: Activity,
        productId: String,
    ): PlayBillingResponseCode

    suspend fun acknowledgePurchase(purchaseToken: String): Boolean
}

internal class DefaultPlayBillingClientAdapter(
    context: Context,
) : PlayBillingClientAdapter {
    private val connectMutex = Mutex()
    private val cachedProducts = ConcurrentHashMap<String, ProductDetails>()
    private var inFlightConnection: CompletableDeferred<Boolean>? = null

    @Volatile
    private var purchasesUpdatedListener: ((PlayBillingPurchaseUpdate) -> Unit)? = null

    private val billingClient: BillingClient =
        BillingClient
            .newBuilder(context.applicationContext)
            .setListener { billingResult, purchases ->
                val mappedCode = billingResult.responseCode.toPlayBillingResponseCode()
                if (mappedCode != PlayBillingResponseCode.OK && mappedCode != PlayBillingResponseCode.USER_CANCELED) {
                    Napier.w(
                        "onPurchasesUpdated error: code=${billingResult.responseCode}, " +
                            "msg=${billingResult.debugMessage}",
                        tag = TAG,
                    )
                }
                val update =
                    PlayBillingPurchaseUpdate(
                        responseCode = mappedCode,
                        purchases = purchases.orEmpty().map(Purchase::toPlayBillingPurchase),
                    )
                purchasesUpdatedListener?.invoke(update)
            }.enablePendingPurchases(
                PendingPurchasesParams
                    .newBuilder()
                    .enableOneTimeProducts()
                    .build(),
            ).enableAutoServiceReconnection()
            .build()

    override fun setPurchasesUpdatedListener(listener: (PlayBillingPurchaseUpdate) -> Unit) {
        purchasesUpdatedListener = listener
    }

    override suspend fun queryOneTimeProduct(productId: String): PlayBillingProduct? {
        if (!ensureConnected()) return null
        val product =
            QueryProductDetailsParams.Product
                .newBuilder()
                .setProductId(productId)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        val params =
            QueryProductDetailsParams
                .newBuilder()
                .setProductList(listOf(product))
                .build()
        val result = billingClient.queryProductDetails(params)
        if (result.billingResult.responseCode != BillingClient.BillingResponseCode.OK) {
            Napier.w(
                "queryProductDetails failed: code=${result.billingResult.responseCode}, " +
                    "msg=${result.billingResult.debugMessage}",
                tag = TAG,
            )
            return null
        }
        val details =
            result.productDetailsList
                ?.firstOrNull { it.productId == productId }
                ?: return null
        cachedProducts[productId] = details
        return PlayBillingProduct(
            productId = details.productId,
            formattedPrice = details.primaryOneTimeOffer()?.formattedPrice,
        )
    }

    override suspend fun queryInAppPurchases(): PlayBillingQueryPurchasesResult {
        if (!ensureConnected()) {
            return PlayBillingQueryPurchasesResult(isSuccess = false, purchases = emptyList())
        }
        val params =
            QueryPurchasesParams
                .newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        val result = billingClient.queryPurchasesAsync(params)
        if (result.billingResult.responseCode != BillingClient.BillingResponseCode.OK) {
            Napier.w(
                "queryPurchasesAsync failed: code=${result.billingResult.responseCode}, " +
                    "msg=${result.billingResult.debugMessage}",
                tag = TAG,
            )
            return PlayBillingQueryPurchasesResult(isSuccess = false, purchases = emptyList())
        }
        return PlayBillingQueryPurchasesResult(
            isSuccess = true,
            purchases = result.purchasesList.map(Purchase::toPlayBillingPurchase),
        )
    }

    override fun launchBillingFlow(
        activity: Activity,
        productId: String,
    ): PlayBillingResponseCode {
        val productDetails = cachedProducts[productId] ?: return PlayBillingResponseCode.ERROR
        val productParamsBuilder =
            BillingFlowParams.ProductDetailsParams
                .newBuilder()
                .setProductDetails(productDetails)
        productDetails
            .primaryOneTimeOffer()
            ?.offerToken
            ?.takeIf(String::isNotEmpty)
            ?.let(productParamsBuilder::setOfferToken)
        val flowParams =
            BillingFlowParams
                .newBuilder()
                .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
                .build()
        val billingResult: BillingResult = billingClient.launchBillingFlow(activity, flowParams)
        val mappedCode = billingResult.responseCode.toPlayBillingResponseCode()
        if (mappedCode != PlayBillingResponseCode.OK && mappedCode != PlayBillingResponseCode.USER_CANCELED) {
            Napier.w(
                "launchBillingFlow failed: code=${billingResult.responseCode}, msg=${billingResult.debugMessage}",
                tag = TAG,
            )
        }
        return mappedCode
    }

    override suspend fun acknowledgePurchase(purchaseToken: String): Boolean {
        if (!ensureConnected()) return false
        val params =
            AcknowledgePurchaseParams
                .newBuilder()
                .setPurchaseToken(purchaseToken)
                .build()
        val result = billingClient.acknowledgePurchase(params)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            Napier.w(
                "acknowledgePurchase failed: code=${result.responseCode}, msg=${result.debugMessage}",
                tag = TAG,
            )
            return false
        }
        return true
    }

    private suspend fun ensureConnected(): Boolean {
        val deferred =
            connectMutex.withLock {
                if (billingClient.isReady) return true
                inFlightConnection?.takeIf { !it.isCompleted } ?: CompletableDeferred<Boolean>().also { created ->
                    inFlightConnection = created
                    billingClient.startConnection(
                        object : BillingClientStateListener {
                            override fun onBillingSetupFinished(billingResult: BillingResult) {
                                val isOk = billingResult.responseCode == BillingClient.BillingResponseCode.OK
                                if (!isOk) {
                                    Napier.w(
                                        "Billing setup failed: code=${billingResult.responseCode}, " +
                                            "msg=${billingResult.debugMessage}",
                                        tag = TAG,
                                    )
                                }
                                created.complete(isOk)
                            }

                            override fun onBillingServiceDisconnected() {
                                created.complete(false)
                            }
                        },
                    )
                }
            }
        return deferred.await()
    }

    private companion object {
        private const val TAG = "PlayBilling"
    }
}

private fun ProductDetails.primaryOneTimeOffer(): ProductDetails.OneTimePurchaseOfferDetails? =
    oneTimePurchaseOfferDetails ?: oneTimePurchaseOfferDetailsList?.firstOrNull()

private fun Purchase.toPlayBillingPurchase(): PlayBillingPurchase =
    PlayBillingPurchase(
        productIds = productsList.map { it.productId },
        purchaseToken = purchaseToken,
        state =
            when (purchaseState) {
                Purchase.PurchaseState.PURCHASED -> PlayBillingPurchaseState.PURCHASED
                Purchase.PurchaseState.PENDING -> PlayBillingPurchaseState.PENDING
                else -> PlayBillingPurchaseState.UNSPECIFIED
            },
        isAcknowledged = isAcknowledged,
    )

private fun Int.toPlayBillingResponseCode(): PlayBillingResponseCode =
    when (this) {
        BillingClient.BillingResponseCode.OK -> PlayBillingResponseCode.OK
        BillingClient.BillingResponseCode.USER_CANCELED -> PlayBillingResponseCode.USER_CANCELED
        BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> PlayBillingResponseCode.ITEM_ALREADY_OWNED
        else -> PlayBillingResponseCode.ERROR
    }
