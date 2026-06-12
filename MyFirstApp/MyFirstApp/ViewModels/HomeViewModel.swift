//
//  HomeViewModel.swift
//  MyFirstApp
//

import Foundation

@Observable
final class HomeViewModel {
    var familyMembers: [FamilyMember] = []
    var guardianCount = 0
    var baseDate = Date()
    var urgentAlert: UrgentAlert?

    private let itemStore: ItemStore

    init(itemStore: ItemStore = .shared) {
        self.itemStore = itemStore
    }

    var recentItems: [ExpiryItem] {
        Array(itemStore.recentItems.prefix(6))
    }

    var expiredCount: Int { itemStore.expiredCount }
    var warningCount: Int { itemStore.warningCount }
    var safeCount: Int {
        itemStore.items.filter { $0.status == .safe }.count
    }

    var greeting: String {
        let hour = Calendar.current.component(.hour, from: Date())
        switch hour {
        case 5..<12: return "早上好"
        case 12..<18: return "下午好"
        default: return "晚上好"
        }
    }

    var baseDateText: String {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        return formatter.string(from: baseDate)
    }

    func loadDisplayData() {
        let calendar = Calendar.current
        let today = calendar.startOfDay(for: Date())

        familyMembers = FamilyStore.shared.members
        guardianCount = familyMembers.count
        baseDate = today

        if let expired = itemStore.items.first(where: { $0.status == .expired }) {
            urgentAlert = UrgentAlert(
                itemName: expired.name,
                title: expired.daysRemaining == 0
                    ? "【\(expired.name)】今天已经到期"
                    : "【\(expired.name)】已过期 \(abs(expired.daysRemaining)) 天",
                location: expired.location,
                advice: "建议不再食用，尽早处理"
            )
        } else if let warning = itemStore.items.first(where: { $0.status == .warning }) {
            urgentAlert = UrgentAlert(
                itemName: warning.name,
                title: "【\(warning.name)】还剩 \(warning.daysRemaining) 天到期",
                location: warning.location,
                advice: "请尽快使用或处理"
            )
        }
    }
}
