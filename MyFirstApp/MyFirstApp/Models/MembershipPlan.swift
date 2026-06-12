//
//  MembershipPlan.swift
//  MyFirstApp
//

import Foundation

struct MembershipPlan: Identifiable, Hashable {
    let id: String
    let title: String
    let price: String
    let subtitle: String
    let badge: String
    let isRecommended: Bool

    static let weekly = MembershipPlan(
        id: "week",
        title: "周卡套餐",
        price: "¥ 3",
        subtitle: "单周临时看护",
        badge: "周卡套餐",
        isRecommended: false
    )

    static let monthly = MembershipPlan(
        id: "month",
        title: "首发月包",
        price: "¥ 9.9",
        subtitle: "多端同步 · 家庭共享",
        badge: "大家庭卡 · 月套餐",
        isRecommended: true
    )

    static let yearly = MembershipPlan(
        id: "year",
        title: "年卡卡包",
        price: "¥ 68",
        subtitle: "全年安心守护",
        badge: "大家庭卡 · 年套餐",
        isRecommended: false
    )

    static let all: [MembershipPlan] = [.weekly, .monthly, .yearly]
}

struct MembershipPrivilege: Identifiable {
    let id = UUID()
    let icon: String
    let title: String
    let subtitle: String
}
