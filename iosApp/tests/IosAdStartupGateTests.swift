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

@main
struct IosAdStartupGateTests {
    static func main() {
        typealias Status = IosAdStartupGate.TrackingStatus
        var passed = 0

        func expect(_ condition: @autoclosure () -> Bool, _ message: String) {
            precondition(condition(), message)
            passed += 1
        }

        var gate = IosAdStartupGate()
        func request(_ status: Status, umpAllowsAds: Bool = true, active: Bool = true) -> Bool {
            gate.canRequestAds(active: active, trackingStatus: status, umpAllowsAds: umpAllowsAds)
        }

        expect(!request(.authorized), "Unknown premium entitlement blocks initialization")
        gate.adsEnabled = true
        expect(!request(.authorized), "Cached UMP cannot start ads before home")
        expect(!gate.canGatherConsent(active: true, trackingStatus: .authorized), "No UMP modal before home")
        gate.homeReached = true
        expect(!request(.notDetermined), "Cached UMP cannot bypass an undecided ATT")
        expect(!gate.canGatherConsent(active: true, trackingStatus: .notDetermined), "No UMP IDFA prompt before the explicit ATT request")

        gate.trackingRequestPending = true
        expect(!request(.notDetermined), "Queued ATT blocks cached UMP ads")
        expect(!request(.authorized), "Observed terminal state is insufficient before the real callback")
        expect(!request(.authorized, active: false), "No initialization while the deferred ATT waits for active")

        gate.completeTrackingRequest(status: .authorized)
        expect(request(.authorized), "Terminal ATT and cached UMP permit ads")
        expect(!request(.authorized, umpAllowsAds: false), "ATT does not replace UMP consent")
        expect(!request(.authorized, active: false), "Background does not load an ad")

        for status in [Status.denied, .restricted] {
            gate.trackingRequestPending = true
            gate.completeTrackingRequest(status: status)
            expect(request(status), "Denied/restricted ATT can still use the legitimate no-IDFA ad path")
            expect(!request(status, umpAllowsAds: false), "No ads when UMP does not allow them")
        }

        // Existing explanation only offers Continue; the OS may dismiss the actual request
        // without a decision, producing a notDetermined callback.
        gate.trackingRequestPending = true
        gate.completeTrackingRequest(status: .notDetermined)
        expect(gate.canGatherConsent(active: true, trackingStatus: .notDetermined), "Actual callback permits a UMP refresh")
        expect(!request(.notDetermined), "No fallback from cached UMP alone")
        gate.consentUpdateFailed()
        expect(!request(.notDetermined), "UMP error cannot enable the unresolved fallback")
        gate.consentUpdateSucceeded(trackingStatus: .notDetermined)
        expect(!request(.notDetermined, umpAllowsAds: false), "Required consent cannot be bypassed")
        expect(request(.notDetermined), "Fresh successful UMP approval enables normal no-IDFA ads after actual callback")
        expect(!request(.notDetermined, active: false), "No fallback while inactive")
        expect(!request(.unknown), "Future unknown ATT states are conservative")

        gate.adsEnabled = false
        expect(!request(.notDetermined), "Premium suppression includes unresolved fallback")
        expect(!request(.authorized), "Premium activation prevents new loads after authorization")
        expect(!gate.canGatherConsent(active: true, trackingStatus: .denied), "No automatic consent form for premium")
        gate.adsEnabled = true
        expect(request(.denied), "Confirmed free status after refund can resume legitimate ads")

        // A fresh session does not reuse the exceptional ATT-completion flag.
        gate = IosAdStartupGate()
        gate.adsEnabled = true
        gate.homeReached = true
        gate.consentUpdateSucceeded(trackingStatus: .notDetermined)
        expect(!request(.notDetermined), "Fresh UMP alone never fabricates an ATT callback")
        print("PASS: \(passed) iOS ad startup gate checks")
    }
}
