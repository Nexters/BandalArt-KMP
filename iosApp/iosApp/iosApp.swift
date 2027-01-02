//
//  iosAppApp.swift
//  iosApp
//
//  Created by 이지훈 on 2/10/25.
//

import SwiftUI
import UIKit
import ComposeApp
import Firebase
import FirebaseCrashlytics
import UserNotifications
import WidgetKit
#if DEBUG
import NectoEventsPlugin
import NectoFilesPlugin
import NectoProcessMetricPlugin
import NectoSDK
import NectoUIControlPlugin
import NectoURLSessionCapturePlugin
#endif

private let deadlineReminderIdentifierPrefix = "deadline.v1."
private let deadlineBandalartIdKey = "deadline_bandalart_id"
private let weeklyReviewReminderIdentifier = "weekly_review.v1"
private let widgetAppGroupIdentifier = "group.com.nexters.bandalart"
private let widgetRecentBandalartIdKey = "ios_widget_recent_bandalart_id"
private let widgetRecentSubGoalIdKey = "ios_widget_recent_sub_goal_id"

final class AppDelegate: NSObject, UIApplicationDelegate, UNUserNotificationCenterDelegate {
    let notificationLaunchBridge = DeadlineNotificationLaunchBridge()
    let deadlineReminderLifecycleBridge = DeadlineReminderLifecycleBridge()
    let adsBridge = IosAdsBridgeImpl()
    let deviceBackupKeyBridge = IosDeviceBackupKeyBridgeImpl()
    let purchaseBridge = IosPurchaseBridgeImpl()
    let widgetLaunchBridge = IosWidgetLaunchBridge()
    let widgetRuntimeBridge = IosWidgetRuntimeBridge(
        selectionWriter: IosWidgetSelectionWriterImpl(),
        timelineReloader: IosWidgetTimelineReloaderImpl()
    )
    private var timeZoneObserver: NSObjectProtocol?
    private var didBecomeActiveObserver: NSObjectProtocol?

    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil
    ) -> Bool {
        #if DEBUG
        NectoSDK.register(URLSessionNetworkPlugin())
        NectoSDK.register(NectoEventsPlugin())
        NectoSDK.register(NectoFilesPlugin(groups: [widgetAppGroupIdentifier]))
        NectoSDK.register(ProcessPerformancePlugin())
        NectoSDK.register(NectoUIControlPlugin())
        NectoSDK.start()
        #endif
        FirebaseApp.configure()
        let crashlytics = Crashlytics.crashlytics()
        crashlytics.setCustomValue("firebase_configured", forKey: "startup_phase")
        crashlytics.setCustomValue(
            FileManager.default.containerURL(
                forSecurityApplicationGroupIdentifier: widgetAppGroupIdentifier
            ) != nil,
            forKey: "app_group_container_available"
        )
        crashlytics.log("Application did finish launching")
        purchaseBridge.start()
        // UMP 동의 양식은 key window가 있어야 띄울 수 있어 앱이 active가 된 뒤 시작한다.
        // cold launch에서도 전달되는 앱 수준 알림을 쓴다. start()는 중복 호출을 무시하고,
        // 동의 양식은 홈에서 ATT 확인을 마친 뒤에만 띄운다.
        didBecomeActiveObserver = NotificationCenter.default.addObserver(
            forName: UIApplication.didBecomeActiveNotification,
            object: nil,
            queue: .main
        ) { [weak self] _ in
            MainActor.assumeIsolated {
                self?.adsBridge.start()
                self?.purchaseBridge.refreshEntitlements()
            }
        }
        UNUserNotificationCenter.current().delegate = self
        timeZoneObserver = NotificationCenter.default.addObserver(
            forName: NSNotification.Name.NSSystemTimeZoneDidChange,
            object: nil,
            queue: .main
        ) { [weak self] _ in
            self?.deadlineReminderLifecycleBridge.record()
        }
        deadlineReminderLifecycleBridge.record()
        return true
    }

    func applicationDidBecomeActive(_ application: UIApplication) {
        deadlineReminderLifecycleBridge.record()
    }

    func applicationSignificantTimeChange(_ application: UIApplication) {
        deadlineReminderLifecycleBridge.record()
    }

    deinit {
        if let timeZoneObserver {
            NotificationCenter.default.removeObserver(timeZoneObserver)
        }
        if let didBecomeActiveObserver {
            NotificationCenter.default.removeObserver(didBecomeActiveObserver)
        }
    }

    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        willPresent notification: UNNotification,
        withCompletionHandler completionHandler: @escaping (UNNotificationPresentationOptions) -> Void
    ) {
        let identifier = notification.request.identifier
        guard identifier.hasPrefix(deadlineReminderIdentifierPrefix) || identifier == weeklyReviewReminderIdentifier else {
            completionHandler([])
            return
        }
        completionHandler([.banner, .list, .sound])
    }

    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        didReceive response: UNNotificationResponse,
        withCompletionHandler completionHandler: @escaping () -> Void
    ) {
        defer { completionHandler() }

        let request = response.notification.request
        if response.actionIdentifier == UNNotificationDefaultActionIdentifier,
           request.identifier == weeklyReviewReminderIdentifier {
            DispatchQueue.main.async { [notificationLaunchBridge] in
                notificationLaunchBridge.recordWeeklyReview()
            }
            return
        }
        guard response.actionIdentifier == UNNotificationDefaultActionIdentifier,
              request.identifier.hasPrefix(deadlineReminderIdentifierPrefix) else {
            return
        }

        let value = request.content.userInfo[deadlineBandalartIdKey]
        let bandalartId: Int64?
        if let stringValue = value as? String {
            bandalartId = Int64(stringValue)
        } else if let numberValue = value as? NSNumber {
            bandalartId = numberValue.int64Value
        } else {
            bandalartId = nil
        }
        if let bandalartId, bandalartId > 0 {
            DispatchQueue.main.async { [notificationLaunchBridge] in
                notificationLaunchBridge.record(bandalartId: bandalartId)
            }
        }
    }
}

private final class IosWidgetSelectionWriterImpl: IosWidgetSelectionWriter {
    private let defaults = UserDefaults(suiteName: widgetAppGroupIdentifier)

    func writeSelection(bandalartId: Int64, subGoalId: Int64) {
        guard let defaults else { return }
        if bandalartId > 0 {
            defaults.set(bandalartId, forKey: widgetRecentBandalartIdKey)
        } else {
            defaults.removeObject(forKey: widgetRecentBandalartIdKey)
        }
        if subGoalId > 0 {
            defaults.set(subGoalId, forKey: widgetRecentSubGoalIdKey)
        } else {
            defaults.removeObject(forKey: widgetRecentSubGoalIdKey)
        }
    }
}

private final class IosWidgetTimelineReloaderImpl: IosWidgetTimelineReloader {
    func reloadTimelines() {
        WidgetCenter.shared.reloadTimelines(ofKind: "BandalartWidget")
    }
}

@main
struct iosApp: App {
    @UIApplicationDelegateAdaptor(AppDelegate.self) private var appDelegate
    @Environment(\.scenePhase) private var scenePhase

    var body: some Scene {
        WindowGroup {
            ContentView(
                notificationLaunchBridge: appDelegate.notificationLaunchBridge,
                deadlineReminderLifecycleBridge: appDelegate.deadlineReminderLifecycleBridge,
                adsBridge: appDelegate.adsBridge,
                deviceBackupKeyBridge: appDelegate.deviceBackupKeyBridge,
                purchaseBridge: appDelegate.purchaseBridge,
                widgetLaunchBridge: appDelegate.widgetLaunchBridge,
                widgetRuntimeBridge: appDelegate.widgetRuntimeBridge
            )
            .onOpenURL { url in
                guard url.scheme == "bandalart",
                      url.host == "widget",
                      let components = URLComponents(url: url, resolvingAgainstBaseURL: false),
                      let value = components.queryItems?.first(where: { $0.name == "bandalartId" })?.value,
                      let bandalartId = Int64(value),
                      bandalartId > 0 else {
                    return
                }
                appDelegate.widgetLaunchBridge.record(bandalartId: bandalartId)
            }
            .onChange(of: scenePhase) { phase in
                if phase == .active {
                    appDelegate.widgetRuntimeBridge.applicationDidBecomeActive()
                }
            }
        }
    }
}
