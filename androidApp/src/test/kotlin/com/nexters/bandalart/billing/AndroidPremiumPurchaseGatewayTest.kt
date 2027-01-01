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
import androidx.lifecycle.LifecycleOwner
import com.nexters.bandalart.core.domain.premium.PREMIUM_PRODUCT_ID
import com.nexters.bandalart.core.domain.premium.PremiumPurchaseResult
import com.nexters.bandalart.core.domain.premium.PremiumStatus
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AndroidPremiumPurchaseGatewayTest {
    private val activity: Activity = mockk(relaxed = true)

    @Test
    fun purchaseSuccessGrantsPremiumAndAcknowledges() =
        runTest {
            val adapter = FakePlayBillingClientAdapter()
            val gateway = gateway(adapter)

            val deferred = async { gateway.purchase() }
            advanceUntilIdle()
            adapter.emitUpdate(
                PlayBillingPurchaseUpdate(
                    responseCode = PlayBillingResponseCode.OK,
                    purchases =
                        listOf(
                            PlayBillingPurchase(
                                productIds = listOf(PREMIUM_PRODUCT_ID),
                                purchaseToken = "token-1",
                                state = PlayBillingPurchaseState.PURCHASED,
                                isAcknowledged = false,
                            ),
                        ),
                ),
            )

            assertEquals(PremiumPurchaseResult.PURCHASED, deferred.await())
            assertEquals(PremiumStatus.PREMIUM, gateway.storeStatus.value)
            assertEquals(listOf("token-1"), adapter.acknowledgedTokens)
        }

    @Test
    fun pendingPurchaseDoesNotGrantPremiumOrAcknowledge() =
        runTest {
            val adapter = FakePlayBillingClientAdapter()
            val gateway = gateway(adapter)

            val deferred = async { gateway.purchase() }
            advanceUntilIdle()
            adapter.emitUpdate(
                PlayBillingPurchaseUpdate(
                    responseCode = PlayBillingResponseCode.OK,
                    purchases =
                        listOf(
                            PlayBillingPurchase(
                                productIds = listOf(PREMIUM_PRODUCT_ID),
                                purchaseToken = "token-pending",
                                state = PlayBillingPurchaseState.PENDING,
                                isAcknowledged = false,
                            ),
                        ),
                ),
            )

            assertEquals(PremiumPurchaseResult.PENDING, deferred.await())
            assertEquals(PremiumStatus.UNKNOWN, gateway.storeStatus.value)
            assertEquals(emptyList<String>(), adapter.acknowledgedTokens)
        }

    @Test
    fun cancelledPurchaseReturnsCancelledWithoutChangingStatus() =
        runTest {
            val adapter = FakePlayBillingClientAdapter()
            val gateway = gateway(adapter)

            val deferred = async { gateway.purchase() }
            advanceUntilIdle()
            adapter.emitUpdate(
                PlayBillingPurchaseUpdate(
                    responseCode = PlayBillingResponseCode.USER_CANCELED,
                    purchases = emptyList(),
                ),
            )

            assertEquals(PremiumPurchaseResult.CANCELLED, deferred.await())
            assertEquals(PremiumStatus.UNKNOWN, gateway.storeStatus.value)
        }

    @Test
    fun failedPurchaseAndMissingActivityReturnFailed() =
        runTest {
            val adapter = FakePlayBillingClientAdapter(launchResult = PlayBillingResponseCode.ERROR)
            val gateway = gateway(adapter)

            assertEquals(PremiumPurchaseResult.FAILED, gateway.purchase())

            val noActivityGateway = gateway(FakePlayBillingClientAdapter(), activityProvider = { null })
            assertEquals(PremiumPurchaseResult.FAILED, noActivityGateway.purchase())
        }

    @Test
    fun purchaseFailsWhenActivityDisappearsDuringProductQuery() =
        runTest {
            var currentActivity: Activity? = activity
            val adapter =
                FakePlayBillingClientAdapter(
                    onQueryProduct = { currentActivity = null },
                )
            val gateway = gateway(adapter, activityProvider = { currentActivity })

            assertEquals(PremiumPurchaseResult.FAILED, gateway.purchase())
            assertEquals(0, adapter.launchCalls)
        }

    @Test
    fun concurrentPurchaseIsRejectedWithoutLaunchingSecondFlow() =
        runTest {
            val adapter = FakePlayBillingClientAdapter()
            val gateway = gateway(adapter)

            val first = async { gateway.purchase() }
            advanceUntilIdle()
            assertEquals(PremiumPurchaseResult.CANCELLED, gateway.purchase())
            assertEquals(1, adapter.launchCalls)

            adapter.emitUpdate(
                PlayBillingPurchaseUpdate(
                    responseCode = PlayBillingResponseCode.USER_CANCELED,
                    purchases = emptyList(),
                ),
            )
            assertEquals(PremiumPurchaseResult.CANCELLED, first.await())
        }

    @Test
    fun staleEmptyRefreshDoesNotOverwriteRecentPurchase() =
        runTest {
            val refreshGate = CompletableDeferred<Unit>()
            val adapter =
                FakePlayBillingClientAdapter(
                    queriedPurchases = PlayBillingQueryPurchasesResult(isSuccess = true, purchases = emptyList()),
                    queryPurchasesGate = refreshGate,
                )
            val gateway = gateway(adapter)

            val refreshDeferred = async { gateway.refreshStatus() }
            advanceUntilIdle()

            adapter.emitUpdate(
                PlayBillingPurchaseUpdate(
                    responseCode = PlayBillingResponseCode.OK,
                    purchases =
                        listOf(
                            PlayBillingPurchase(
                                productIds = listOf(PREMIUM_PRODUCT_ID),
                                purchaseToken = "token-race",
                                state = PlayBillingPurchaseState.PURCHASED,
                                isAcknowledged = false,
                            ),
                        ),
                ),
            )
            advanceUntilIdle()
            assertEquals(PremiumStatus.PREMIUM, gateway.storeStatus.value)

            refreshGate.complete(Unit)
            assertEquals(PremiumStatus.PREMIUM, refreshDeferred.await())
            assertEquals(PremiumStatus.PREMIUM, gateway.storeStatus.value)
        }

    @Test
    fun acknowledgeFailureIsRetriedOnNextRefresh() =
        runTest {
            val unacknowledgedPurchase =
                PlayBillingPurchase(
                    productIds = listOf(PREMIUM_PRODUCT_ID),
                    purchaseToken = "token-retry",
                    state = PlayBillingPurchaseState.PURCHASED,
                    isAcknowledged = false,
                )
            val adapter =
                FakePlayBillingClientAdapter(
                    acknowledgeSuccess = false,
                    queriedPurchases = PlayBillingQueryPurchasesResult(true, listOf(unacknowledgedPurchase)),
                )
            val gateway = gateway(adapter)

            val deferred = async { gateway.purchase() }
            advanceUntilIdle()
            adapter.emitUpdate(
                PlayBillingPurchaseUpdate(
                    responseCode = PlayBillingResponseCode.OK,
                    purchases = listOf(unacknowledgedPurchase),
                ),
            )

            assertEquals(PremiumPurchaseResult.PURCHASED, deferred.await())
            assertEquals(PremiumStatus.PREMIUM, gateway.storeStatus.value)
            assertEquals(listOf("token-retry"), adapter.acknowledgedTokens)

            adapter.acknowledgeSuccess = true
            assertEquals(PremiumStatus.PREMIUM, gateway.restore())
            assertEquals(listOf("token-retry", "token-retry"), adapter.acknowledgedTokens)
        }

    @Test
    fun itemAlreadyOwnedRefreshesAndReturnsPurchased() =
        runTest {
            val owned =
                PlayBillingPurchase(
                    productIds = listOf(PREMIUM_PRODUCT_ID),
                    purchaseToken = "token-owned",
                    state = PlayBillingPurchaseState.PURCHASED,
                    isAcknowledged = false,
                )
            val adapter =
                FakePlayBillingClientAdapter(
                    launchResult = PlayBillingResponseCode.ITEM_ALREADY_OWNED,
                    queriedPurchases = PlayBillingQueryPurchasesResult(true, listOf(owned)),
                )
            val gateway = gateway(adapter)

            assertEquals(PremiumPurchaseResult.PURCHASED, gateway.purchase())
            assertEquals(PremiumStatus.PREMIUM, gateway.storeStatus.value)
            assertEquals(listOf("token-owned"), adapter.acknowledgedTokens)
        }

    @Test
    fun restoreUpdatesToFreeWhenRevokedAndReturnsUnknownOnQueryFailure() =
        runTest {
            val owned =
                PlayBillingPurchase(
                    productIds = listOf(PREMIUM_PRODUCT_ID),
                    purchaseToken = "token-1",
                    state = PlayBillingPurchaseState.PURCHASED,
                    isAcknowledged = true,
                )
            val adapter =
                FakePlayBillingClientAdapter(
                    queriedPurchases = PlayBillingQueryPurchasesResult(true, listOf(owned)),
                )
            val gateway = gateway(adapter)

            assertEquals(PremiumStatus.PREMIUM, gateway.restore())
            assertEquals(PremiumStatus.PREMIUM, gateway.storeStatus.value)

            adapter.queriedPurchases = PlayBillingQueryPurchasesResult(isSuccess = false, purchases = emptyList())
            assertEquals(PremiumStatus.UNKNOWN, gateway.restore())
            assertEquals(PremiumStatus.PREMIUM, gateway.storeStatus.value)

            adapter.queriedPurchases = PlayBillingQueryPurchasesResult(isSuccess = true, purchases = emptyList())
            assertEquals(PremiumStatus.FREE, gateway.restore())
            assertEquals(PremiumStatus.FREE, gateway.storeStatus.value)
        }

    @Test
    fun unrelatedProductPurchaseDoesNotGrantPremium() =
        runTest {
            val otherProduct =
                PlayBillingPurchase(
                    productIds = listOf("other_product"),
                    purchaseToken = "token-other",
                    state = PlayBillingPurchaseState.PURCHASED,
                    isAcknowledged = false,
                )
            val adapter =
                FakePlayBillingClientAdapter(
                    queriedPurchases = PlayBillingQueryPurchasesResult(true, listOf(otherProduct)),
                )
            val gateway = gateway(adapter)

            assertEquals(PremiumStatus.FREE, gateway.restore())
            assertEquals(emptyList<String>(), adapter.acknowledgedTokens)
        }

    @Test
    fun onStartTriggersBackgroundRefresh() =
        runTest {
            val owned =
                PlayBillingPurchase(
                    productIds = listOf(PREMIUM_PRODUCT_ID),
                    purchaseToken = "token-start",
                    state = PlayBillingPurchaseState.PURCHASED,
                    isAcknowledged = true,
                )
            val adapter =
                FakePlayBillingClientAdapter(
                    queriedPurchases = PlayBillingQueryPurchasesResult(true, listOf(owned)),
                )
            val gateway = gateway(adapter)

            gateway.onStart(mockk<LifecycleOwner>(relaxed = true))
            advanceUntilIdle()

            assertEquals(PremiumStatus.PREMIUM, gateway.storeStatus.value)
        }

    @Test
    fun productPriceReturnsFormattedPriceOrNullWhenUnavailable() =
        runTest {
            val adapter = FakePlayBillingClientAdapter(product = PlayBillingProduct(PREMIUM_PRODUCT_ID, "₩4,900"))
            val gateway = gateway(adapter)
            assertEquals("₩4,900", gateway.productPrice())

            adapter.product = null
            assertNull(gateway.productPrice())
        }

    private fun TestScope.gateway(
        adapter: FakePlayBillingClientAdapter,
        activityProvider: () -> Activity? = { activity },
    ): AndroidPremiumPurchaseGateway {
        val dispatcher = StandardTestDispatcher(testScheduler)
        return AndroidPremiumPurchaseGateway(
            billingAdapter = adapter,
            scope = this,
            activityProvider = activityProvider,
            mainDispatcher = dispatcher,
        )
    }

    private class FakePlayBillingClientAdapter(
        var product: PlayBillingProduct? = PlayBillingProduct(PREMIUM_PRODUCT_ID, "₩4,900"),
        var launchResult: PlayBillingResponseCode = PlayBillingResponseCode.OK,
        var queriedPurchases: PlayBillingQueryPurchasesResult =
            PlayBillingQueryPurchasesResult(isSuccess = true, purchases = emptyList()),
        var acknowledgeSuccess: Boolean = true,
        private val onQueryProduct: () -> Unit = {},
        private val queryPurchasesGate: CompletableDeferred<Unit>? = null,
    ) : PlayBillingClientAdapter {
        private var listener: ((PlayBillingPurchaseUpdate) -> Unit)? = null
        val acknowledgedTokens = mutableListOf<String>()
        var launchCalls = 0
            private set

        override fun setPurchasesUpdatedListener(listener: (PlayBillingPurchaseUpdate) -> Unit) {
            this.listener = listener
        }

        override suspend fun queryOneTimeProduct(productId: String): PlayBillingProduct? {
            onQueryProduct()
            return product?.takeIf { it.productId == productId }
        }

        override suspend fun queryInAppPurchases(): PlayBillingQueryPurchasesResult {
            queryPurchasesGate?.await()
            return queriedPurchases
        }

        override fun launchBillingFlow(
            activity: Activity,
            productId: String,
        ): PlayBillingResponseCode {
            launchCalls += 1
            return launchResult
        }

        override suspend fun acknowledgePurchase(purchaseToken: String): Boolean {
            acknowledgedTokens += purchaseToken
            return acknowledgeSuccess
        }

        fun emitUpdate(update: PlayBillingPurchaseUpdate) {
            listener?.invoke(update)
        }
    }
}
