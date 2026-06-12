//
//  BarcodeProductLookup.swift
//  MyFirstApp
//

import Foundation

/// 本地条码库，接入后端后可替换为 API 查询
enum BarcodeProductLookup {
    private static let catalog: [String: (name: String, emoji: String, category: ExpiryCategory)] = [
        "6901234567890": ("明治酸奶 450g", "🥛", .food),
        "6901028300018": ("纽翠斯猫粮 5.4kg", "🐱", .pet),
        "6902567890123": ("迪奥唇膏 #999", "💄", .cosmetics),
        "6903123456789": ("维生素C片", "💊", .medicine),
        "6909876543210": ("全麦面包", "🍞", .food)
    ]

    static func lookup(barcode: String) -> ScannedProduct {
        if let item = catalog[barcode] {
            return ScannedProduct(
                barcode: barcode,
                name: item.name,
                emoji: item.emoji,
                category: item.category
            )
        }

        return ScannedProduct(
            barcode: barcode,
            name: "未知商品",
            emoji: "📦",
            category: .food
        )
    }

    static var mockBarcode: String { "6901234567890" }
}
