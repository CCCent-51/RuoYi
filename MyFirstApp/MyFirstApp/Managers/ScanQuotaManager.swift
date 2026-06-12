//
//  ScanQuotaManager.swift
//  MyFirstApp
//

import Foundation

@Observable
final class ScanQuotaManager {
    static let shared = ScanQuotaManager()

    private let dailyLimit = 3
    private let storage = StorageManager.shared
    private let usedCountKey = "scan_used_count"
    private let lastScanDateKey = "scan_last_date"

    private init() {}

    var remainingToday: Int {
        resetIfNewDay()
        let used = Int(storage.string(forKey: usedCountKey) ?? "0") ?? 0
        return max(0, dailyLimit - used)
    }

    func canScan() -> Bool {
        remainingToday > 0
    }

    @discardableResult
    func consumeScan() -> Bool {
        resetIfNewDay()
        guard canScan() else { return false }

        let used = Int(storage.string(forKey: usedCountKey) ?? "0") ?? 0
        storage.set("\(used + 1)", forKey: usedCountKey)
        storage.set(todayString(), forKey: lastScanDateKey)
        return true
    }

    private func resetIfNewDay() {
        let lastDate = storage.string(forKey: lastScanDateKey) ?? ""
        if lastDate != todayString() {
            storage.set("0", forKey: usedCountKey)
            storage.set(todayString(), forKey: lastScanDateKey)
        }
    }

    private func todayString() -> String {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        return formatter.string(from: Date())
    }
}
