/*
 * Copyright 2026 easyhooon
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

package com.nexters.bandalart.ads

import com.nexters.bandalart.core.common.RewardedAdPurpose
import com.nexters.bandalart.core.common.RewardedAdResult
import platform.UIKit.UIView

/** Implemented by the Swift app target, where Google Mobile Ads is linked through SPM. */
interface IosAdsBridge {
    /** 프리미엄 확인 전이나 프리미엄 상태에서는 광고 초기화 및 새 요청을 하지 않는다. */
    fun setAdsEnabled(enabled: Boolean)

    fun makeBannerView(): UIView

    fun showRewarded(
        requestId: Long,
        purpose: RewardedAdPurpose,
        completion: (RewardedAdResult) -> Unit,
    )

    fun consumeRewarded(requestId: Long)

    /** UMP 개인정보 옵션 필요 여부가 바뀔 때마다 호출한다. 등록 즉시 현재 값도 전달한다. */
    fun observePrivacyOptionsRequired(onChange: (Boolean) -> Unit)

    fun showPrivacyOptions()

    /** ATT 권한을 아직 묻지 않았으면 true. */
    fun isTrackingAuthorizationNotDetermined(): Boolean

    /** ATT 시스템 팝업을 띄우고, 사용자가 답하면 main thread에서 [completion]을 호출한다. */
    fun requestTrackingAuthorization(completion: () -> Unit)

    /** 홈에서 ATT 확인을 마친 뒤 호출한다. 이때부터 UMP 동의 양식을 띄울 수 있다. */
    fun requestConsentOnHome()
}
