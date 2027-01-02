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

import AppTrackingTransparency
import ComposeApp
import GoogleMobileAds
import UIKit
import UserMessagingPlatform

private enum AdUnitID {
#if DEBUG || BANDALART_TEST_ADS
    static let banner = "ca-app-pub-3940256099942544/2435281174"
    static let rewardedBandalartCreation = "ca-app-pub-3940256099942544/1712485313"
    static let rewardedCloudBackup = "ca-app-pub-3940256099942544/1712485313"
#else
    static let banner = "ca-app-pub-5570932833347277/4693940934"
    static let rewardedBandalartCreation = "ca-app-pub-5570932833347277/2754173309"
    static let rewardedCloudBackup = "ca-app-pub-5570932833347277/5251786621"
#endif

    static let rewardedUnitIDs = Set([rewardedBandalartCreation, rewardedCloudBackup])

    static func rewarded(for purpose: CommonRewardedAdPurpose) -> String {
        switch purpose {
        case .bandalartCreation:
            rewardedBandalartCreation
        case .cloudBackup:
            rewardedCloudBackup
        default:
            fatalError("Unsupported rewarded ad purpose")
        }
    }
}

@MainActor
final class IosAdsBridgeImpl: NSObject, @preconcurrency IosAdsBridge, FullScreenContentDelegate {
    private let bannerViews = NSHashTable<IosBannerAdView>.weakObjects()

    private var isInitialized = false
    private var isConsentRequested = false
    private var startupGate = IosAdStartupGate()
    private var pendingTrackingCompletion: (() -> Void)?
    private var isMobileAdsStartRequested = false
    private var isAdsUnavailable = false
    private var privacyOptionsRequirementListener: ((KotlinBoolean) -> Void)?
    private var loadingRewardedAdUnitIDs = Set<String>()
    private struct CachedRewardedAd {
        let ad: RewardedAd
        let loadedAt: TimeInterval
    }

    private var rewardedAds: [String: CachedRewardedAd] = [:]
    private static let rewardedCacheLifetime: TimeInterval = 55 * 60
    private static let rewardedPreparationTimeout: TimeInterval = 20
    private var activeRewardedAd: RewardedAd?
    private var activeRewardedAdUnitID: String?
    private var pendingRequestID: Int64?
    private var pendingRewardedAdUnitID: String?
    private var pendingCompletion: ((CommonRewardedAdResult) -> Void)?
    private var didEarnReward = false
    private var isRewardedDismissed = false

    private var isAppActive: Bool {
        UIApplication.shared.applicationState == .active
    }

    private var trackingStatus: IosAdStartupGate.TrackingStatus {
        switch ATTrackingManager.trackingAuthorizationStatus {
        case .notDetermined: .notDetermined
        case .authorized: .authorized
        case .denied: .denied
        case .restricted: .restricted
        @unknown default: .unknown
        }
    }

    private var canGatherConsent: Bool {
        startupGate.canGatherConsent(active: isAppActive, trackingStatus: trackingStatus)
    }

    private var canRequestAds: Bool {
        // UMP's cached permission is meaningful only after this session's refresh was requested.
        guard isConsentRequested, canGatherConsent else { return false }
        return startupGate.canRequestAds(
            active: isAppActive,
            trackingStatus: trackingStatus,
            umpAllowsAds: ConsentInformation.shared.canRequestAds
        )
    }

    func setAdsEnabled(enabled: Bool) {
        guard startupGate.adsEnabled != enabled else { return }
        startupGate.adsEnabled = enabled
        if enabled {
            start()
        } else {
            // A queued (not yet presented) ATT request is no longer relevant.
            if let completion = pendingTrackingCompletion {
                pendingTrackingCompletion = nil
                startupGate.trackingRequestPending = false
                completion()
            }
            discardPreparedAds()
        }
    }

    func isTrackingAuthorizationNotDetermined() -> Bool {
        trackingStatus == .notDetermined
    }

    /// Only the explicit home explanation confirmation can request ATT.
    /// If the app just became inactive, defer that same request until active, not a new prompt.
    func requestTrackingAuthorization(completion: @escaping () -> Void) {
        guard startupGate.adsEnabled, trackingStatus == .notDetermined,
              !startupGate.trackingRequestPending else {
            completion()
            return
        }
        startupGate.trackingRequestPending = true
        pendingTrackingCompletion = completion
        requestTrackingWhenActive()
    }

    private func requestTrackingWhenActive() {
        guard isAppActive, startupGate.adsEnabled, let completion = pendingTrackingCompletion else { return }
        pendingTrackingCompletion = nil
        guard trackingStatus == .notDetermined else {
            startupGate.completeTrackingRequest(status: trackingStatus)
            completion()
            return
        }
        ATTrackingManager.requestTrackingAuthorization { [weak self] status in
            // The actual callback may return notDetermined if the system dismissed the prompt.
            Task { @MainActor in
                guard let self else {
                    completion()
                    return
                }
                let completedStatus: IosAdStartupGate.TrackingStatus
                switch status {
                case .notDetermined: completedStatus = .notDetermined
                case .authorized: completedStatus = .authorized
                case .denied: completedStatus = .denied
                case .restricted: completedStatus = .restricted
                @unknown default: completedStatus = .unknown
                }
                self.startupGate.completeTrackingRequest(status: completedStatus)
                completion()
                self.start()
            }
        }
    }

    /// The home flow calls this only after the ATT callback, or when ATT was already answered.
    func requestConsentOnHome() {
        startupGate.homeReached = true
        start()
    }

    /// Called on each app activation. Refresh UMP every eligible app launch.
    /// Cached UMP consent cannot bypass home/ATT ordering.
    func start() {
        guard isAppActive, startupGate.adsEnabled else { return }
        requestTrackingWhenActive()
        guard canGatherConsent else { return }

        if !isConsentRequested {
            isConsentRequested = true
            ConsentInformation.shared.requestConsentInfoUpdate(with: consentRequestParameters()) { [weak self] error in
                Task { @MainActor in
                    guard let self else { return }
                    if let error {
                        NSLog("Consent info update failed: %@", error.localizedDescription)
                        self.startupGate.consentUpdateFailed()
                        self.finishConsentGathering()
                        return
                    }
                    self.startupGate.consentUpdateSucceeded(trackingStatus: self.trackingStatus)
                    guard self.canGatherConsent else {
                        // Never present a modal while inactive or after premium activation.
                        self.isConsentRequested = false
                        return
                    }

                    if self.trackingStatus == .notDetermined {
                        // The actual ATT callback already completed without a decision.
                        // Do not show another UMP IDFA prompt. A fresh successful UMP
                        // response must allow ads; iOS has not authorized IDFA.
                        self.finishConsentGathering()
                        return
                    }
                    ConsentForm.loadAndPresentIfRequired(from: Self.topViewController()) { [weak self] formError in
                        Task { @MainActor in
                            if let formError {
                                NSLog("Consent form failed: %@", formError.localizedDescription)
                            }
                            self?.finishConsentGathering()
                        }
                    }
                }
            }
        }

        // UMP can now report previously collected consent. The exceptional unresolved
        // ATT path requires the fresh update callback instead of cached consent.
        prepareAdsIfAllowed()
        presentRewardedIfReady()
    }

    func observePrivacyOptionsRequired(onChange: @escaping (KotlinBoolean) -> Void) {
        privacyOptionsRequirementListener = onChange
        onChange(KotlinBoolean(value: isPrivacyOptionsRequired))
    }

    func showPrivacyOptions() {
        ConsentForm.presentPrivacyOptionsForm(from: Self.topViewController()) { [weak self] formError in
            Task { @MainActor in
                if let formError {
                    NSLog("Privacy options form failed: %@", formError.localizedDescription)
                }
                self?.finishConsentGathering()
            }
        }
    }

    private var isPrivacyOptionsRequired: Bool {
        ConsentInformation.shared.privacyOptionsRequirementStatus == .required
    }

    private func finishConsentGathering() {
        privacyOptionsRequirementListener?(KotlinBoolean(value: isPrivacyOptionsRequired))
        if canRequestAds {
            prepareAdsIfAllowed()
        } else if !ConsentInformation.shared.canRequestAds ||
                    (trackingStatus == .notDetermined && !startupGate.refreshedConsentAfterUnresolvedRequest) {
            isAdsUnavailable = true
            isConsentRequested = false
            discardPreparedAds()
        }
    }

    private func discardPreparedAds() {
        bannerViews.allObjects.forEach { $0.discardAd() }
        rewardedAds.removeAll()
        if pendingRequestID != nil, activeRewardedAd == nil {
            finishRewarded(with: .failed)
        }
    }

    private func consentRequestParameters() -> RequestParameters {
        let parameters = RequestParameters()
        #if DEBUG
        // Xcode scheme 환경 변수 UMP_DEBUG_EEA=1이면 시뮬레이터를 EEA 사용자로 보고 동의 양식을 확인한다.
        if ProcessInfo.processInfo.environment["UMP_DEBUG_EEA"] == "1" {
            let debugSettings = DebugSettings()
            debugSettings.geography = .EEA
            parameters.debugSettings = debugSettings
        }
        #endif
        return parameters
    }

    private static func topViewController() -> UIViewController? {
        let keyWindow = UIApplication.shared.connectedScenes
            .compactMap { $0 as? UIWindowScene }
            .flatMap(\.windows)
            .first(where: \.isKeyWindow)
        var top = keyWindow?.rootViewController
        while let presented = top?.presentedViewController {
            top = presented
        }
        return top
    }

    private func prepareAdsIfAllowed() {
        guard canRequestAds else { return }
        isAdsUnavailable = false
        if isInitialized {
            bannerViews.allObjects.forEach { $0.loadAdIfNeeded() }
            AdUnitID.rewardedUnitIDs.forEach { loadRewardedIfNeeded(adUnitID: $0) }
        } else {
            startMobileAdsIfNeeded()
        }
    }

    private func startMobileAdsIfNeeded() {
        guard canRequestAds, !isMobileAdsStartRequested else { return }
        isMobileAdsStartRequested = true

        let requestConfiguration = MobileAds.shared.requestConfiguration
        requestConfiguration.setPublisherFirstPartyIDEnabled(false)

        MobileAds.shared.start { [weak self] _ in
            Task { @MainActor in
                guard let self else { return }
                self.isInitialized = true
                self.prepareAdsIfAllowed()
            }
        }
    }

    func makeBannerView() -> UIView {
        let bannerView = IosBannerAdView(adUnitID: AdUnitID.banner)
        bannerViews.add(bannerView)
        if isInitialized, canRequestAds {
            bannerView.loadAdIfNeeded()
        }
        return bannerView
    }

    func showRewarded(
        requestId: Int64,
        purpose: CommonRewardedAdPurpose,
        completion: @escaping (CommonRewardedAdResult) -> Void
    ) {
        guard startupGate.adsEnabled, pendingRequestID == nil, activeRewardedAd == nil, !isAdsUnavailable else {
            completion(.failed)
            return
        }

        pendingRequestID = requestId
        pendingRewardedAdUnitID = AdUnitID.rewarded(for: purpose)
        pendingCompletion = completion
        presentRewardedIfReady()
        // Bound consent/load/presenter waits, not the time the user spends watching.
        DispatchQueue.main.asyncAfter(deadline: .now() + Self.rewardedPreparationTimeout) { [weak self] in
            guard let self, self.pendingRequestID == requestId, self.activeRewardedAd == nil else {
                return
            }
            NSLog("Rewarded ad preparation timed out")
            self.finishRewarded(with: .failed)
        }
    }

    func consumeRewarded(requestId: Int64) {
        guard pendingRequestID == requestId else { return }
        pendingCompletion = nil
        if activeRewardedAd == nil {
            pendingRequestID = nil
            pendingRewardedAdUnitID = nil
        }
    }

    func adDidDismissFullScreenContent(_ ad: FullScreenPresentingAd) {
        isRewardedDismissed = true
        if didEarnReward {
            finishRewarded(with: .rewarded)
            return
        }

        let requestID = pendingRequestID
        DispatchQueue.main.asyncAfter(deadline: .now() + 1) { [weak self] in
            guard let self, self.pendingRequestID == requestID, self.activeRewardedAd != nil else {
                return
            }
            self.finishRewarded(with: self.didEarnReward ? .rewarded : .dismissed)
        }
    }

    func ad(
        _ ad: FullScreenPresentingAd,
        didFailToPresentFullScreenContentWithError error: Error
    ) {
        NSLog("Rewarded ad failed to present: %@", error.localizedDescription)
        finishRewarded(with: .failed)
    }

    private func presentRewardedIfReady() {
        guard canRequestAds, isInitialized, activeRewardedAd == nil, let pendingRewardedAdUnitID else { return }
        discardExpiredRewardedAd(adUnitID: pendingRewardedAdUnitID)
        guard let cached = rewardedAds[pendingRewardedAdUnitID] else {
            loadRewardedIfNeeded(adUnitID: pendingRewardedAdUnitID)
            return
        }
        guard UIApplication.shared.applicationState == .active,
              let presenter = Self.topViewController(),
              presenter.viewIfLoaded?.window != nil,
              !presenter.isBeingDismissed else {
            return
        }

        rewardedAds.removeValue(forKey: pendingRewardedAdUnitID)
        let rewardedAd = cached.ad
        activeRewardedAd = rewardedAd
        activeRewardedAdUnitID = pendingRewardedAdUnitID
        didEarnReward = false
        isRewardedDismissed = false
        rewardedAd.present(from: presenter) { [weak self] in
            guard let self else { return }
            self.didEarnReward = true
            if self.isRewardedDismissed {
                self.finishRewarded(with: .rewarded)
            }
        }
    }

    private func discardExpiredRewardedAd(adUnitID: String) {
        if let cached = rewardedAds[adUnitID],
           ProcessInfo.processInfo.systemUptime - cached.loadedAt >= Self.rewardedCacheLifetime {
            rewardedAds.removeValue(forKey: adUnitID)
        }
    }

    private func loadRewardedIfNeeded(adUnitID: String) {
        discardExpiredRewardedAd(adUnitID: adUnitID)
        guard canRequestAds, isInitialized,
              rewardedAds[adUnitID] == nil,
              activeRewardedAdUnitID != adUnitID,
              !loadingRewardedAdUnitIDs.contains(adUnitID) else {
            return
        }

        loadingRewardedAdUnitIDs.insert(adUnitID)
        Task { @MainActor [weak self] in
            guard let self else { return }
            guard self.canRequestAds else {
                self.loadingRewardedAdUnitIDs.remove(adUnitID)
                return
            }
            do {
                let ad = try await RewardedAd.load(
                    with: adUnitID,
                    request: Request()
                )
                self.loadingRewardedAdUnitIDs.remove(adUnitID)
                // An ad finishing after a background or premium/consent change is not usable.
                guard self.canRequestAds else { return }
                ad.fullScreenContentDelegate = self
                self.rewardedAds[adUnitID] = CachedRewardedAd(
                    ad: ad,
                    loadedAt: ProcessInfo.processInfo.systemUptime
                )
                if self.pendingRewardedAdUnitID == adUnitID {
                    self.presentRewardedIfReady()
                }
            } catch {
                self.loadingRewardedAdUnitIDs.remove(adUnitID)
                NSLog("Rewarded ad failed to load: %@", error.localizedDescription)
                if self.pendingRewardedAdUnitID == adUnitID {
                    self.finishRewarded(with: .failed)
                }
            }
        }
    }

    private func finishRewarded(with result: CommonRewardedAdResult) {
        let completion = pendingCompletion
        let completedAdUnitID = activeRewardedAdUnitID ?? pendingRewardedAdUnitID
        pendingRequestID = nil
        pendingRewardedAdUnitID = nil
        pendingCompletion = nil
        activeRewardedAd = nil
        activeRewardedAdUnitID = nil
        didEarnReward = false
        isRewardedDismissed = false
        completion?(result)
        if let completedAdUnitID {
            loadRewardedIfNeeded(adUnitID: completedAdUnitID)
        }
    }
}

@MainActor
private final class IosBannerAdView: UIView, BannerViewDelegate {
    private let adUnitID: String
    private var bannerView: BannerView?
    private var successfulResponseCount = 0

    init(adUnitID: String) {
        self.adUnitID = adUnitID
        super.init(frame: .zero)
        backgroundColor = .clear
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func loadAdIfNeeded() {
        guard bannerView == nil else { return }
        // Keep even SDK view construction behind the first-request gate.
        let view = BannerView(adSize: AdSizeBanner)
        bannerView = view
        view.adUnitID = adUnitID
        view.delegate = self
        view.isHidden = true
        view.translatesAutoresizingMaskIntoConstraints = false
        addSubview(view)
        NSLayoutConstraint.activate([
            view.centerXAnchor.constraint(equalTo: centerXAnchor),
            view.centerYAnchor.constraint(equalTo: centerYAnchor),
        ])
        logBanner("request phase=initial")
        view.load(Request())
    }

    func discardAd() {
        bannerView?.delegate = nil
        bannerView?.removeFromSuperview()
        bannerView = nil
        successfulResponseCount = 0
    }

    func bannerViewDidReceiveAd(_ bannerView: BannerView) {
        guard self.bannerView === bannerView else { return }
        successfulResponseCount += 1
        bannerView.isHidden = false
        let phase = successfulResponseCount == 1 ? "initial" : "refresh"
        let responseID = bannerView.responseInfo?.responseIdentifier ?? "unknown"
        logBanner("response phase=\(phase) responseId=\(responseID)")
    }

    func bannerView(_ bannerView: BannerView, didFailToReceiveAdWithError error: Error) {
        guard self.bannerView === bannerView else { return }
        let phase = successfulResponseCount == 0 ? "initial_failed" : "refresh_failed"
        if successfulResponseCount == 0 {
            bannerView.isHidden = true
        }
        NSLog("Banner ad response phase=%@ error=%@", phase, error.localizedDescription)
    }

    private func logBanner(_ message: String) {
#if DEBUG || BANDALART_TEST_ADS
        NSLog("Banner ad %@", message)
#endif
    }
}
