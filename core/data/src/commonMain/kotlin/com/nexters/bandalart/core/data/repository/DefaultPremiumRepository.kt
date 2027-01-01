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

package com.nexters.bandalart.core.data.repository

import com.nexters.bandalart.core.datastore.BandalartDataStore
import com.nexters.bandalart.core.domain.premium.NoOpPremiumPurchaseGateway
import com.nexters.bandalart.core.domain.premium.PremiumPurchaseGateway
import com.nexters.bandalart.core.domain.premium.PremiumPurchaseResult
import com.nexters.bandalart.core.domain.premium.PremiumStatus
import com.nexters.bandalart.core.domain.premium.resolvePremiumStatus
import com.nexters.bandalart.core.domain.repository.PremiumRepository
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class DefaultPremiumRepository(
    private val gateway: PremiumPurchaseGateway,
    private val bandalartDataStore: BandalartDataStore,
) : PremiumRepository {
    private val persistMutex = Mutex()
    private var lastPersistedStatus: PremiumStatus? = null

    override val status: Flow<PremiumStatus> =
        combine(
            gateway.storeStatus.onEach(::saveVerifiedStatus),
            bandalartDataStore.lastVerifiedPremium,
            ::resolvePremiumStatus,
        ).distinctUntilChanged()

    override suspend fun isPremium(): Boolean =
        resolvePremiumStatus(
            storeStatus = gateway.storeStatus.value,
            lastVerifiedPremium = bandalartDataStore.lastVerifiedPremium.first(),
        ) == PremiumStatus.PREMIUM

    override suspend fun productPrice(): String? = gateway.productPrice()

    override suspend fun purchase(): PremiumPurchaseResult =
        gateway.purchase().also { result ->
            if (result == PremiumPurchaseResult.PURCHASED) saveVerifiedStatus(PremiumStatus.PREMIUM)
        }

    override suspend fun restore(): PremiumStatus = gateway.restore().also { status -> saveVerifiedStatus(status) }

    private suspend fun saveVerifiedStatus(status: PremiumStatus) {
        if (status == PremiumStatus.UNKNOWN || gateway === NoOpPremiumPurchaseGateway) return
        withContext(NonCancellable) {
            persistMutex.withLock {
                if (lastPersistedStatus == status) return@withLock
                bandalartDataStore.setLastVerifiedPremium(status == PremiumStatus.PREMIUM)
                lastPersistedStatus = status
            }
        }
    }
}
