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

package com.nexters.bandalart.core.domain.premium

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

const val PREMIUM_PRODUCT_ID = "bandalart_premium"

enum class PremiumStatus {
    /** 스토어 확인 전이고 마지막 확인 기록도 없다. */
    UNKNOWN,
    FREE,
    PREMIUM,
}

enum class PremiumPurchaseResult {
    PURCHASED,

    /** 결제 승인을 기다리는 중이라 아직 혜택을 주지 않는다. */
    PENDING,
    CANCELLED,
    FAILED,
}

/**
 * Play Billing, StoreKit 2와 통신하는 플랫폼 경계.
 *
 * 스토어 호출만 맡고, 상태 판단과 cache는 [PremiumRepository]가 공통 코드에서 처리한다.
 */
interface PremiumPurchaseGateway {
    /** 스토어에서 확인한 구매 상태. 아직 확인하지 못했거나 조회에 실패하면 UNKNOWN이다. */
    val storeStatus: StateFlow<PremiumStatus>

    /** 스토어가 현지화한 가격. 상품을 불러오지 못하면 null이다. */
    suspend fun productPrice(): String?

    /** PURCHASED를 돌려주기 전에 [storeStatus]를 PREMIUM으로 바꿔 둔다. */
    suspend fun purchase(): PremiumPurchaseResult

    /** 스토어와 다시 동기화한 뒤 상태를 돌려준다. UNKNOWN이 아닌 상태를 돌려주기 전에 [storeStatus]도 함께 갱신한다. 실패하면 UNKNOWN이다. */
    suspend fun restore(): PremiumStatus
}

/** 결제를 제공하지 않는 플랫폼용. 항상 무료 사용자로 본다. */
object NoOpPremiumPurchaseGateway : PremiumPurchaseGateway {
    override val storeStatus: StateFlow<PremiumStatus> = MutableStateFlow(PremiumStatus.FREE).asStateFlow()

    override suspend fun productPrice(): String? = null

    override suspend fun purchase(): PremiumPurchaseResult = PremiumPurchaseResult.FAILED

    override suspend fun restore(): PremiumStatus = PremiumStatus.FREE
}

/**
 * 스토어 상태와 마지막으로 확인한 기록을 합쳐 현재 상태를 정한다.
 *
 * 스토어가 답하기 전이나 오프라인일 때는 마지막 확인 기록을 따른다. 그래야 유료 사용자에게
 * 앱 시작 직후 광고가 잠깐 보이지 않는다.
 */
fun resolvePremiumStatus(
    storeStatus: PremiumStatus,
    lastVerifiedPremium: Boolean?,
): PremiumStatus =
    when {
        storeStatus != PremiumStatus.UNKNOWN -> storeStatus
        lastVerifiedPremium == true -> PremiumStatus.PREMIUM
        lastVerifiedPremium == false -> PremiumStatus.FREE
        else -> PremiumStatus.UNKNOWN
    }

/**
 * 배너와 종료 다이얼로그 광고처럼 사용자가 고르지 않은 광고를 보여도 되면 true.
 *
 * 확인 전(UNKNOWN)에도 숨겨 유료 사용자에게 광고가 잠깐 보이지 않게 한다. 보상형 광고는
 * 확인된 PREMIUM만 건너뛰므로 이 값을 쓰지 않는다.
 */
val PremiumStatus.showsPassiveAds: Boolean
    get() = this == PremiumStatus.FREE
