//
//  IosPurchaseBridgeImpl.swift
//  iosApp
//

import Foundation
import StoreKit
import ComposeApp

@MainActor
final class IosPurchaseBridgeImpl: NSObject, @preconcurrency IosPurchaseBridge {
    private let defaultProductId = "bandalart_premium"
    private var statusObserver: ((DomainPremiumStatus) -> Void)?
    private var currentStatus: DomainPremiumStatus = .unknown
    private var statusRevision: UInt64 = 0
    private var isPurchasing = false
    private var activeRefreshTask: Task<DomainPremiumStatus, Never>?
    private nonisolated(unsafe) var updatesTask: Task<Void, Never>?

    func start() {
        guard updatesTask == nil else { return }
        updatesTask = Task { [weak self] in
            for await verification in Transaction.updates {
                await self?.handleTransactionUpdate(verification)
            }
        }
        refreshEntitlements()
    }

    func observeStoreStatus(onChange: @escaping (DomainPremiumStatus) -> Void) {
        statusObserver = onChange
        onChange(currentStatus)
    }

    func refreshEntitlements() {
        Task { @MainActor [weak self] in
            guard let self else { return }
            await self.refreshEntitlementsSerialized(productId: self.defaultProductId)
        }
    }

    func fetchProductPrice(
        productId: String,
        completion: @escaping (String?) -> Void
    ) {
        Task { @MainActor in
            do {
                let products = try await Product.products(for: [productId])
                completion(products.first?.displayPrice)
            } catch {
                NSLog("[StoreKit] fetchProductPrice failed: %@", error.localizedDescription)
                completion(nil)
            }
        }
    }

    func purchase(
        productId: String,
        completion: @escaping (DomainPremiumPurchaseResult) -> Void
    ) {
        guard !isPurchasing else {
            completion(.cancelled)
            return
        }
        isPurchasing = true
        Task { @MainActor [weak self] in
            guard let self else {
                completion(.failed)
                return
            }
            defer { self.isPurchasing = false }
            do {
                guard let product = try await Product.products(for: [productId]).first else {
                    NSLog("[StoreKit] product not found: %@", productId)
                    completion(.failed)
                    return
                }
                let result = try await product.purchase()
                switch result {
                case .success(let verification):
                    switch verification {
                    case .verified(let transaction):
                        if transaction.productID == productId && transaction.revocationDate == nil {
                            self.statusRevision &+= 1
                            self.emitStatus(.premium)
                            await transaction.finish()
                            completion(.purchased)
                        } else {
                            await transaction.finish()
                            completion(.failed)
                        }
                    case .unverified(_, let error):
                        NSLog("[StoreKit] unverified purchase: %@", error.localizedDescription)
                        completion(.failed)
                    }
                case .pending:
                    completion(.pending)
                case .userCancelled:
                    completion(.cancelled)
                @unknown default:
                    completion(.failed)
                }
            } catch {
                NSLog("[StoreKit] purchase failed: %@", error.localizedDescription)
                completion(.failed)
            }
        }
    }

    func restore(
        productId: String,
        completion: @escaping (DomainPremiumStatus) -> Void
    ) {
        Task { @MainActor [weak self] in
            guard let self else {
                completion(.unknown)
                return
            }
            do {
                try await AppStore.sync()
                let resolved = await self.refreshEntitlementsSerialized(productId: productId)
                completion(resolved)
            } catch {
                NSLog("[StoreKit] AppStore.sync failed: %@", error.localizedDescription)
                completion(.unknown)
            }
        }
    }

    private func handleTransactionUpdate(_ verification: VerificationResult<Transaction>) async {
        switch verification {
        case .verified(let transaction):
            guard transaction.productID == defaultProductId else { return }
            if transaction.revocationDate == nil {
                statusRevision &+= 1
                emitStatus(.premium)
            } else {
                await refreshEntitlementsSerialized(productId: defaultProductId)
            }
            await transaction.finish()
        case .unverified(_, let error):
            NSLog("[StoreKit] unverified transaction update: %@", error.localizedDescription)
        }
    }

    @discardableResult
    private func refreshEntitlementsSerialized(productId: String) async -> DomainPremiumStatus {
        let previousTask = activeRefreshTask
        let task = Task<DomainPremiumStatus, Never> { @MainActor [weak self] in
            _ = await previousTask?.value
            guard let self else { return .unknown }
            return await self.refreshEntitlementsInternal(productId: productId)
        }
        activeRefreshTask = task
        return await task.value
    }

    private func refreshEntitlementsInternal(productId: String) async -> DomainPremiumStatus {
        let startRevision = statusRevision
        var hasValidEntitlement = false
        for await verification in Transaction.currentEntitlements {
            if case .verified(let transaction) = verification,
               transaction.productID == productId,
               transaction.revocationDate == nil {
                hasValidEntitlement = true
                break
            }
        }

        guard statusRevision == startRevision else {
            // 조회 도중 결제/환불 이벤트가 상태를 먼저 바꿨으면 오래된 스냅샷을 버린다.
            return currentStatus
        }

        let resolved: DomainPremiumStatus = hasValidEntitlement ? .premium : .free
        statusRevision &+= 1
        emitStatus(resolved)
        return resolved
    }

    private func emitStatus(_ status: DomainPremiumStatus) {
        currentStatus = status
        statusObserver?(status)
    }

    deinit {
        updatesTask?.cancel()
    }
}
