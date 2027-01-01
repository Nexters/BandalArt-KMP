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
import android.app.Application
import android.os.Bundle
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.nexters.bandalart.core.domain.premium.PREMIUM_PRODUCT_ID
import com.nexters.bandalart.core.domain.premium.PremiumPurchaseGateway
import com.nexters.bandalart.core.domain.premium.PremiumPurchaseResult
import com.nexters.bandalart.core.domain.premium.PremiumStatus
import io.github.aakira.napier.Napier
import java.lang.ref.WeakReference
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@Suppress("TooManyFunctions")
internal class AndroidPremiumPurchaseGateway(
    private val billingAdapter: PlayBillingClientAdapter,
    private val scope: CoroutineScope,
    private val activityProvider: () -> Activity?,
    private val mainDispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
    private val productId: String = PREMIUM_PRODUCT_ID,
) : PremiumPurchaseGateway,
    DefaultLifecycleObserver {
    private val _storeStatus = MutableStateFlow(PremiumStatus.UNKNOWN)
    override val storeStatus: StateFlow<PremiumStatus> = _storeStatus.asStateFlow()

    private val purchaseMutex = Mutex()
    private val refreshMutex = Mutex()
    private val acknowledgeMutex = Mutex()
    private val acknowledgedTokens = mutableSetOf<String>()
    private val statusRevision = AtomicLong(0L)

    @Volatile
    private var activePurchase: CompletableDeferred<PremiumPurchaseResult>? = null

    init {
        billingAdapter.setPurchasesUpdatedListener { update ->
            scope.launch {
                handlePurchasesUpdated(update)
            }
        }
    }

    override fun onStart(owner: LifecycleOwner) {
        refreshInBackground()
    }

    fun refreshInBackground() {
        scope.launch {
            refreshStatus()
        }
    }

    @Suppress("TooGenericExceptionCaught")
    override suspend fun productPrice(): String? =
        try {
            billingAdapter.queryOneTimeProduct(productId)?.formattedPrice
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Napier.w("Failed to query product price: ${exception.message}", tag = TAG)
            null
        }

    @Suppress("TooGenericExceptionCaught", "ReturnCount")
    override suspend fun purchase(): PremiumPurchaseResult {
        if (!purchaseMutex.tryLock()) return PremiumPurchaseResult.CANCELLED
        try {
            if (withContext(mainDispatcher) { activityProvider() } == null) {
                return PremiumPurchaseResult.FAILED
            }
            val product =
                try {
                    billingAdapter.queryOneTimeProduct(productId)
                } catch (exception: CancellationException) {
                    throw exception
                } catch (exception: Exception) {
                    Napier.w("Failed to prepare product for purchase: ${exception.message}", tag = TAG)
                    null
                } ?: return PremiumPurchaseResult.FAILED

            val deferred = CompletableDeferred<PremiumPurchaseResult>()
            try {
                val launchCode =
                    withContext(mainDispatcher) {
                        val currentActivity = activityProvider() ?: return@withContext null
                        activePurchase = deferred
                        val code = billingAdapter.launchBillingFlow(currentActivity, product.productId)
                        if (code != PlayBillingResponseCode.OK && activePurchase === deferred) {
                            activePurchase = null
                        }
                        code
                    } ?: return PremiumPurchaseResult.FAILED

                return when (launchCode) {
                    PlayBillingResponseCode.OK -> deferred.await()
                    PlayBillingResponseCode.USER_CANCELED -> PremiumPurchaseResult.CANCELLED
                    PlayBillingResponseCode.ITEM_ALREADY_OWNED -> resolveAlreadyOwned()
                    PlayBillingResponseCode.ERROR -> PremiumPurchaseResult.FAILED
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Napier.w("Failed to launch billing flow: ${exception.message}", tag = TAG)
                return PremiumPurchaseResult.FAILED
            } finally {
                if (activePurchase === deferred) {
                    activePurchase = null
                }
            }
        } finally {
            purchaseMutex.unlock()
        }
    }

    override suspend fun restore(): PremiumStatus = refreshStatus()

    @Suppress("TooGenericExceptionCaught")
    suspend fun refreshStatus(): PremiumStatus =
        refreshMutex.withLock {
            val startRevision = statusRevision.get()
            val result =
                try {
                    billingAdapter.queryInAppPurchases()
                } catch (exception: CancellationException) {
                    throw exception
                } catch (exception: Exception) {
                    Napier.w("Failed to query in-app purchases: ${exception.message}", tag = TAG)
                    return@withLock PremiumStatus.UNKNOWN
                }
            if (!result.isSuccess) return@withLock PremiumStatus.UNKNOWN

            val ownedPurchases = result.purchases.filter(::isPurchasedPremium)
            if (ownedPurchases.isNotEmpty()) {
                statusRevision.incrementAndGet()
                _storeStatus.value = PremiumStatus.PREMIUM
                acknowledgeAll(ownedPurchases)
                PremiumStatus.PREMIUM
            } else if (statusRevision.compareAndSet(startRevision, startRevision + 1)) {
                _storeStatus.value = PremiumStatus.FREE
                PremiumStatus.FREE
            } else {
                // 조회 도중 결제 콜백이 먼저 PREMIUM을 반영했으면 오래된 FREE 스냅샷을 버린다.
                _storeStatus.value
            }
        }

    private suspend fun handlePurchasesUpdated(update: PlayBillingPurchaseUpdate) {
        val result =
            when (update.responseCode) {
                PlayBillingResponseCode.OK -> handleSuccessfulPurchaseUpdate(update.purchases)
                PlayBillingResponseCode.USER_CANCELED -> PremiumPurchaseResult.CANCELLED
                PlayBillingResponseCode.ITEM_ALREADY_OWNED -> resolveAlreadyOwned()
                PlayBillingResponseCode.ERROR -> PremiumPurchaseResult.FAILED
            }
        activePurchase?.complete(result)
    }

    private suspend fun handleSuccessfulPurchaseUpdate(purchases: List<PlayBillingPurchase>): PremiumPurchaseResult {
        val ownedPurchases = purchases.filter(::isPurchasedPremium)
        if (ownedPurchases.isNotEmpty()) {
            statusRevision.incrementAndGet()
            _storeStatus.value = PremiumStatus.PREMIUM
            acknowledgeAll(ownedPurchases)
            return PremiumPurchaseResult.PURCHASED
        }
        val hasPending = purchases.any(::isPendingPremium)
        if (hasPending) {
            return PremiumPurchaseResult.PENDING
        }
        return PremiumPurchaseResult.FAILED
    }

    private suspend fun resolveAlreadyOwned(): PremiumPurchaseResult =
        if (refreshStatus() == PremiumStatus.PREMIUM) {
            PremiumPurchaseResult.PURCHASED
        } else {
            PremiumPurchaseResult.FAILED
        }

    @Suppress("TooGenericExceptionCaught")
    private suspend fun acknowledgeAll(purchases: List<PlayBillingPurchase>) {
        acknowledgeMutex.withLock {
            purchases
                .filter { !it.isAcknowledged && it.purchaseToken !in acknowledgedTokens }
                .forEach { purchase ->
                    try {
                        if (billingAdapter.acknowledgePurchase(purchase.purchaseToken)) {
                            acknowledgedTokens += purchase.purchaseToken
                        }
                    } catch (exception: CancellationException) {
                        throw exception
                    } catch (exception: Exception) {
                        Napier.w("Failed to acknowledge purchase: ${exception.message}", tag = TAG)
                    }
                }
        }
    }

    private fun isPurchasedPremium(purchase: PlayBillingPurchase): Boolean =
        purchase.state == PlayBillingPurchaseState.PURCHASED && productId in purchase.productIds

    private fun isPendingPremium(purchase: PlayBillingPurchase): Boolean =
        purchase.state == PlayBillingPurchaseState.PENDING && productId in purchase.productIds

    companion object {
        private const val TAG = "PlayBilling"

        fun create(
            application: Application,
            scope: CoroutineScope,
        ): AndroidPremiumPurchaseGateway {
            val tracker = ResumedActivityTracker(application)
            return AndroidPremiumPurchaseGateway(
                billingAdapter = DefaultPlayBillingClientAdapter(application),
                scope = scope,
                activityProvider = tracker::currentResumedActivity,
            )
        }
    }
}

private class ResumedActivityTracker(
    application: Application,
) : Application.ActivityLifecycleCallbacks {
    @Volatile
    private var resumedActivity = WeakReference<Activity>(null)

    init {
        application.registerActivityLifecycleCallbacks(this)
    }

    fun currentResumedActivity(): Activity? = resumedActivity.get()?.takeUnless { it.isFinishing || it.isDestroyed }

    override fun onActivityResumed(activity: Activity) {
        resumedActivity = WeakReference(activity)
    }

    override fun onActivityPaused(activity: Activity) {
        if (resumedActivity.get() === activity) {
            resumedActivity = WeakReference(null)
        }
    }

    override fun onActivityCreated(
        activity: Activity,
        savedInstanceState: Bundle?,
    ) = Unit

    override fun onActivityStarted(activity: Activity) = Unit

    override fun onActivityStopped(activity: Activity) = Unit

    override fun onActivitySaveInstanceState(
        activity: Activity,
        outState: Bundle,
    ) = Unit

    override fun onActivityDestroyed(activity: Activity) {
        if (resumedActivity.get() === activity) {
            resumedActivity = WeakReference(null)
        }
    }
}
