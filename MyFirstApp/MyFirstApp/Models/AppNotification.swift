//
//  AppNotification.swift
//  MyFirstApp
//

import Foundation

struct AppNotification: Identifiable {
    let id: UUID
    let title: String
    let body: String
    let time: String
    let date: String
    var isRead: Bool

    static let mockList: [AppNotification] = [
        AppNotification(
            id: UUID(),
            title: "iOS 系统消息推送通知 🚨",
            body: "【明治酸奶 450g】已到达食用安全极限值，请尽快处理。该物品登记于冰箱冷藏区，建议今日内饮用完毕。",
            time: "09:00",
            date: "2026-06-10",
            isRead: false
        ),
        AppNotification(
            id: UUID(),
            title: "已于前天过期 🚨",
            body: "【Dior 口红 #999】已于 2026-06-08 过期，登记位置：卧室梳妆台。建议停止使用并妥善处理。",
            time: "08:30",
            date: "2026-06-10",
            isRead: false
        ),
        AppNotification(
            id: UUID(),
            title: "还有 5 天，该整理啦 ⏰",
            body: "【Nutrience 猫粮 5.4kg】还有 5 天到期，登记位置：阳台储物柜。建议提前规划采购。",
            time: "07:15",
            date: "2026-06-09",
            isRead: true
        )
    ]
}
