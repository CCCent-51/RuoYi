//
//  ExpiryItem.swift
//  MyFirstApp
//

import Foundation
import SwiftUI

enum ExpiryCategory: String, CaseIterable, Codable, Identifiable {
    case food = "食品"
    case cosmetics = "美妆"
    case pet = "宠物"
    case medicine = "药品"
    case other = "其他"

    var id: String { rawValue }

    var icon: String {
        switch self {
        case .food: return "fork.knife"
        case .medicine: return "cross.case.fill"
        case .cosmetics: return "sparkles"
        case .pet: return "pawprint.fill"
        case .other: return "square.grid.2x2"
        }
    }

    var color: Color {
        switch self {
        case .food: return Color(red: 0.95, green: 0.55, blue: 0.2)
        case .medicine: return Color(red: 0.25, green: 0.65, blue: 0.95)
        case .cosmetics: return Color(red: 0.85, green: 0.4, blue: 0.75)
        case .pet: return Color(red: 0.55, green: 0.45, blue: 0.35)
        case .other: return Color(red: 0.5, green: 0.5, blue: 0.55)
        }
    }

    var defaultEmoji: String {
        switch self {
        case .food: return "🍽️"
        case .cosmetics: return "💄"
        case .pet: return "🐾"
        case .medicine: return "💊"
        case .other: return "📦"
        }
    }
}

enum ExpiryStatus {
    case safe
    case warning
    case expired

    var color: Color {
        switch self {
        case .safe: return Color(red: 0.2, green: 0.65, blue: 0.4)
        case .warning: return Color(red: 0.9, green: 0.45, blue: 0.15)
        case .expired: return Color(red: 0.9, green: 0.3, blue: 0.3)
        }
    }

    var badgeBackground: Color {
        switch self {
        case .safe: return Color(red: 0.88, green: 0.96, blue: 0.9)
        case .warning: return Color(red: 1.0, green: 0.93, blue: 0.82)
        case .expired: return Color(red: 1.0, green: 0.9, blue: 0.9)
        }
    }

    var cardBackground: Color {
        switch self {
        case .safe: return Color(red: 0.93, green: 0.98, blue: 0.95)
        case .warning: return Color(red: 1.0, green: 0.97, blue: 0.9)
        case .expired: return Color(red: 1.0, green: 0.94, blue: 0.94)
        }
    }
}

enum ItemListFilter: String, CaseIterable, Identifiable {
    case all = "全部"
    case warning = "临期"
    case expired = "已过期"

    var id: String { rawValue }
}

struct ExpiryItem: Identifiable, Codable, Equatable, Hashable {
    var id: Int
    var name: String
    var emoji: String
    var category: ExpiryCategory
    var expiryDate: Date
    var quantity: String
    var location: String
    var barcode: String?
    var alertDays: Int
    var registeredBy: String
    var note: String?

    func hash(into hasher: inout Hasher) {
        hasher.combine(id)
    }

    init(
        id: Int,
        name: String,
        emoji: String,
        category: ExpiryCategory,
        expiryDate: Date,
        quantity: String,
        location: String,
        barcode: String? = nil,
        alertDays: Int = 3,
        registeredBy: String = "小明",
        note: String? = nil
    ) {
        self.id = id
        self.name = name
        self.emoji = emoji
        self.category = category
        self.expiryDate = expiryDate
        self.quantity = quantity
        self.location = location
        self.barcode = barcode
        self.alertDays = alertDays
        self.registeredBy = registeredBy
        self.note = note
    }

    init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        id = try container.decode(Int.self, forKey: .id)
        name = try container.decode(String.self, forKey: .name)
        emoji = try container.decode(String.self, forKey: .emoji)
        category = try container.decode(ExpiryCategory.self, forKey: .category)
        expiryDate = try container.decode(Date.self, forKey: .expiryDate)
        quantity = try container.decode(String.self, forKey: .quantity)
        location = try container.decode(String.self, forKey: .location)
        barcode = try container.decodeIfPresent(String.self, forKey: .barcode)
        alertDays = try container.decodeIfPresent(Int.self, forKey: .alertDays) ?? 3
        registeredBy = try container.decodeIfPresent(String.self, forKey: .registeredBy) ?? "小明"
        note = try container.decodeIfPresent(String.self, forKey: .note)
    }

    var daysRemaining: Int {
        Calendar.current.dateComponents(
            [.day],
            from: Calendar.current.startOfDay(for: .now),
            to: Calendar.current.startOfDay(for: expiryDate)
        ).day ?? 0
    }

    var status: ExpiryStatus {
        if daysRemaining < 0 { return .expired }
        if daysRemaining <= 7 { return .warning }
        return .safe
    }

    var listBadgeText: String {
        if daysRemaining < 0 {
            return "已过期 \(abs(daysRemaining)) 天"
        }
        if daysRemaining <= 7 {
            return "急! 剩 \(daysRemaining) 天"
        }
        return "还剩 \(daysRemaining) 天"
    }

    var badgeText: String { listBadgeText }

    var subtitle: String {
        "存量: \(quantity) • 当前放置 【\(location)】"
    }

    var formattedExpiryDate: String {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        return formatter.string(from: expiryDate)
    }

    var displayBarcode: String {
        barcode ?? "—"
    }

    var detailCountdownTitle: String {
        if daysRemaining < 0 {
            return "\(abs(daysRemaining)) 天前过期"
        }
        if daysRemaining == 0 {
            return "今天到期"
        }
        return "还剩 \(daysRemaining) 天"
    }

    var detailCountdownSubtitle: String {
        switch status {
        case .expired: return "已失效丢弃预警"
        case .warning: return "临期特急预警中"
        case .safe: return "状态良好守护中"
        }
    }

    var detailButlerNote: String {
        if let note, !note.isEmpty { return note }
        switch status {
        case .expired:
            return "已过期 \(abs(daysRemaining)) 天，不建议继续使用，可尽早处理。"
        case .warning:
            return "距离到期仅剩 \(daysRemaining) 天，建议优先安排使用。"
        case .safe:
            return "当前状态良好，请继续保持 \(location) 存放。"
        }
    }

    var countdownGradient: [Color] {
        switch status {
        case .expired:
            return [
                Color(red: 0.95, green: 0.36, blue: 0.38),
                Color(red: 0.82, green: 0.22, blue: 0.32)
            ]
        case .warning:
            return [
                Color(red: 0.98, green: 0.62, blue: 0.22),
                Color(red: 0.92, green: 0.45, blue: 0.18)
            ]
        case .safe:
            return [
                Color(red: 0.28, green: 0.62, blue: 0.95),
                Color(red: 0.22, green: 0.48, blue: 0.88)
            ]
        }
    }
}

struct UrgentAlert: Identifiable {
    let id = UUID()
    let itemName: String
    let title: String
    let location: String
    let advice: String
}

struct AddItemPrefill: Equatable {
    var name: String
    var emoji: String
    var category: ExpiryCategory
    var barcode: String?
}
