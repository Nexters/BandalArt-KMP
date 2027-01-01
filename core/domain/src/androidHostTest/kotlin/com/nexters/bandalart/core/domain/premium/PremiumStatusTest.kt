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

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PremiumStatusTest {
    @Test
    fun knownStoreStatusWinsOverCache() {
        assertEquals(PremiumStatus.FREE, resolvePremiumStatus(PremiumStatus.FREE, lastVerifiedPremium = true))
        assertEquals(PremiumStatus.PREMIUM, resolvePremiumStatus(PremiumStatus.PREMIUM, lastVerifiedPremium = false))
    }

    @Test
    fun unknownStoreStatusFallsBackToCache() {
        assertEquals(PremiumStatus.PREMIUM, resolvePremiumStatus(PremiumStatus.UNKNOWN, lastVerifiedPremium = true))
        assertEquals(PremiumStatus.FREE, resolvePremiumStatus(PremiumStatus.UNKNOWN, lastVerifiedPremium = false))
        assertEquals(PremiumStatus.UNKNOWN, resolvePremiumStatus(PremiumStatus.UNKNOWN, lastVerifiedPremium = null))
    }

    @Test
    fun passiveAdsShowOnlyForConfirmedFreeUsers() {
        assertTrue(PremiumStatus.FREE.showsPassiveAds)
        assertFalse(PremiumStatus.UNKNOWN.showsPassiveAds)
        assertFalse(PremiumStatus.PREMIUM.showsPassiveAds)
    }
}
