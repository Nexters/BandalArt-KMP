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

import com.nexters.bandalart.core.domain.premium.PREMIUM_PRODUCT_ID
import com.nexters.bandalart.core.domain.premium.PremiumPurchaseGateway
import com.nexters.bandalart.core.domain.premium.PremiumPurchaseResult
import com.nexters.bandalart.core.domain.premium.PremiumStatus
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex

/** Implemented by the Swift app target using StoreKit 2. */
interface IosPurchaseBridge {
    /** 스토어 상태가 확인되거나 바뀔 때마다 호출한다. 등록 즉시 현재 상태도 전달한다. */
    fun observeStoreStatus(onChange: (PremiumStatus) -> Unit)

    /** 현지화 가격을 조회해 [completion]으로 전달한다. 불러오지 못하면 null. */
    fun fetchProductPrice(
        productId: String,
        completion: (String?) -> Unit,
    )

    /** 구매 시트를 띄우고 결과를 [completion]으로 전달한다. PURCHASED 전달 전에 storeStatus도 갱신한다. */
    fun purchase(
        productId: String,
        completion: (PremiumPurchaseResult) -> Unit,
    )

    /** AppStore.sync() 후 entitlement를 다시 조회해 결과를 [completion]으로 전달한다. 실패하면 UNKNOWN. */
    fun restore(
        productId: String,
        completion: (PremiumStatus) -> Unit,
    )
}

internal class IosPremiumPurchaseGateway(
    private val bridge: IosPurchaseBridge,
    private val productId: String = PREMIUM_PRODUCT_ID,
) : PremiumPurchaseGateway {
    private val _storeStatus = MutableStateFlow(PremiumStatus.UNKNOWN)
    override val storeStatus: StateFlow<PremiumStatus> = _storeStatus.asStateFlow()

    private val purchaseMutex = Mutex()

    init {
        bridge.observeStoreStatus { status ->
            _storeStatus.value = status
        }
    }

    override suspend fun productPrice(): String? {
        val deferred = CompletableDeferred<String?>()
        bridge.fetchProductPrice(productId) { price ->
            deferred.complete(price)
        }
        return deferred.await()
    }

    override suspend fun purchase(): PremiumPurchaseResult {
        if (!purchaseMutex.tryLock()) return PremiumPurchaseResult.CANCELLED
        return try {
            val deferred = CompletableDeferred<PremiumPurchaseResult>()
            bridge.purchase(productId) { result ->
                if (result == PremiumPurchaseResult.PURCHASED) {
                    _storeStatus.value = PremiumStatus.PREMIUM
                }
                deferred.complete(result)
            }
            deferred.await()
        } finally {
            purchaseMutex.unlock()
        }
    }

    override suspend fun restore(): PremiumStatus {
        val deferred = CompletableDeferred<PremiumStatus>()
        bridge.restore(productId) { status ->
            if (status != PremiumStatus.UNKNOWN) {
                _storeStatus.value = status
            }
            deferred.complete(status)
        }
        return deferred.await()
    }
}
