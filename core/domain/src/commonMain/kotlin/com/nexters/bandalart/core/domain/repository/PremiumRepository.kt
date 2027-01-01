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

package com.nexters.bandalart.core.domain.repository

import com.nexters.bandalart.core.domain.premium.PremiumPurchaseResult
import com.nexters.bandalart.core.domain.premium.PremiumStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** 광고 제거와 무제한 반다라트를 주는 평생권 상태. 백업에는 포함하지 않는다. */
interface PremiumRepository {
    val status: Flow<PremiumStatus>

    suspend fun isPremium(): Boolean

    suspend fun productPrice(): String?

    suspend fun purchase(): PremiumPurchaseResult

    suspend fun restore(): PremiumStatus
}

object NoOpPremiumRepository : PremiumRepository {
    override val status: Flow<PremiumStatus> = flowOf(PremiumStatus.FREE)

    override suspend fun isPremium(): Boolean = false

    override suspend fun productPrice(): String? = null

    override suspend fun purchase(): PremiumPurchaseResult = PremiumPurchaseResult.FAILED

    override suspend fun restore(): PremiumStatus = PremiumStatus.FREE
}
