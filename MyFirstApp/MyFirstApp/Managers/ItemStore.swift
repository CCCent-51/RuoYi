//
//  ItemStore.swift
//  MyFirstApp
//

import Foundation

@Observable
final class ItemStore {
    static let shared = ItemStore()

    var items: [ExpiryItem] = []
    var pendingAddPrefill: AddItemPrefill?
    var shouldShowAddSheet = false
    var shouldSwitchToItemsTab = false

    private let storage = StorageManager.shared
    private let itemsKey = "saved_items"
    private var nextId = 1

    private init() {
        load()
        if items.isEmpty {
            loadMockData()
        }
    }

    var warningCount: Int {
        items.filter { $0.status == .warning }.count
    }

    var expiredCount: Int {
        items.filter { $0.status == .expired }.count
    }

    var recentItems: [ExpiryItem] {
        items.sorted { $0.daysRemaining < $1.daysRemaining }
    }

    func add(_ item: ExpiryItem) {
        items.append(item)
        save()
    }

    func remove(id: Int) {
        items.removeAll { $0.id == id }
        save()
    }

    func item(id: Int) -> ExpiryItem? {
        items.first { $0.id == id }
    }

    func openAddSheet(prefill: AddItemPrefill? = nil) {
        pendingAddPrefill = prefill
        shouldShowAddSheet = true
    }

    func openAddFromScan(_ product: ScannedProduct) {
        pendingAddPrefill = AddItemPrefill(
            name: product.name,
            emoji: product.emoji,
            category: product.category,
            barcode: product.barcode
        )
        shouldShowAddSheet = true
        shouldSwitchToItemsTab = true
    }

    func consumeAddSheetRequest() {
        shouldShowAddSheet = false
    }

    func consumeTabSwitchRequest() {
        shouldSwitchToItemsTab = false
    }

    func makeNewId() -> Int {
        let id = nextId
        nextId += 1
        return id
    }

    private func save() {
        guard let data = try? JSONEncoder().encode(items) else { return }
        storage.setData(data, forKey: itemsKey)
        nextId = (items.map(\.id).max() ?? 0) + 1
    }

    private func load() {
        guard let data = storage.data(forKey: itemsKey),
              let decoded = try? JSONDecoder().decode([ExpiryItem].self, from: data) else {
            return
        }
        items = decoded
        nextId = (items.map(\.id).max() ?? 0) + 1
    }

    private func loadMockData() {
        let calendar = Calendar.current
        let today = calendar.startOfDay(for: Date())

        items = [
            ExpiryItem(id: 1, name: "明治酸奶 450g", emoji: "🥛", category: .food,
                       expiryDate: today, quantity: "1盒", location: "冰箱",
                       barcode: nil, alertDays: 3, registeredBy: "小明", note: nil),
            ExpiryItem(id: 2, name: "纽翠斯猫粮 5.4kg", emoji: "🐱", category: .pet,
                       expiryDate: calendar.date(byAdding: .day, value: 5, to: today)!,
                       quantity: "1袋", location: "厨房",
                       barcode: nil, alertDays: 3, registeredBy: "小明", note: nil),
            ExpiryItem(id: 3, name: "迪奥唇膏 #999", emoji: "💄", category: .cosmetics,
                       expiryDate: calendar.date(byAdding: .day, value: -2, to: today)!,
                       quantity: "1支", location: "卧室",
                       barcode: "3348901231821", alertDays: 3, registeredBy: "小明",
                       note: "已过期 2 天，不建议再度上唇涂抹，可留作展示纪念。"),
            ExpiryItem(id: 4, name: "海天生抽 500ml", emoji: "🧴", category: .food,
                       expiryDate: calendar.date(byAdding: .day, value: 30, to: today)!,
                       quantity: "1瓶", location: "厨房",
                       barcode: nil, alertDays: 3, registeredBy: "小明", note: nil),
            ExpiryItem(id: 5, name: "布洛芬胶囊", emoji: "💊", category: .medicine,
                       expiryDate: calendar.date(byAdding: .day, value: 90, to: today)!,
                       quantity: "1盒", location: "药箱",
                       barcode: nil, alertDays: 3, registeredBy: "小明", note: nil),
            ExpiryItem(id: 6, name: "全麦面包", emoji: "🍞", category: .food,
                       expiryDate: calendar.date(byAdding: .day, value: 4, to: today)!,
                       quantity: "2袋", location: "厨房",
                       barcode: nil, alertDays: 3, registeredBy: "小明", note: nil)
        ]
        nextId = 7
        save()
    }
}
