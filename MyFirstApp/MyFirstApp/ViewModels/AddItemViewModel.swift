//
//  AddItemViewModel.swift
//  MyFirstApp
//

import Foundation

@Observable
final class AddItemViewModel {
    var name = ""
    var category: ExpiryCategory = .food
    var quantity = 1
    var expiryDate = Calendar.current.date(byAdding: .day, value: 7, to: Date()) ?? Date()
    var location = "冰箱"
    var alertDays = 3.0
    var barcode: String?

    static let locations = ["冰箱", "厨房", "卧室", "药箱", "梳妆台", "客厅"]

    private let itemStore: ItemStore

    init(itemStore: ItemStore = .shared, prefill: AddItemPrefill? = nil) {
        self.itemStore = itemStore
        if let prefill {
            name = prefill.name
            category = prefill.category
            barcode = prefill.barcode
        }
    }

    var canSave: Bool {
        !name.trimmingCharacters(in: .whitespaces).isEmpty && !location.isEmpty
    }

    var expiryDateText: String {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy/MM/dd"
        return formatter.string(from: expiryDate)
    }

    func save() {
        guard canSave else { return }

        let item = ExpiryItem(
            id: itemStore.makeNewId(),
            name: name.trimmingCharacters(in: .whitespaces),
            emoji: category.defaultEmoji,
            category: category,
            expiryDate: expiryDate,
            quantity: "\(quantity)件",
            location: location,
            barcode: barcode,
            alertDays: Int(alertDays),
            registeredBy: "小明",
            note: nil
        )
        itemStore.add(item)
    }
}
