//
//  ItemsViewModel.swift
//  MyFirstApp
//

import Foundation

@Observable
final class ItemsViewModel {
    var searchText = ""
    var selectedFilter: ItemListFilter = .all

    private let itemStore: ItemStore

    init(itemStore: ItemStore = .shared) {
        self.itemStore = itemStore
    }

    var allCount: Int { itemStore.items.count }
    var warningCount: Int { itemStore.warningCount }
    var expiredCount: Int { itemStore.expiredCount }

    var filteredItems: [ExpiryItem] {
        var result = itemStore.items

        switch selectedFilter {
        case .all:
            break
        case .warning:
            result = result.filter { $0.status == .warning }
        case .expired:
            result = result.filter { $0.status == .expired }
        }

        if !searchText.isEmpty {
            let keyword = searchText.lowercased()
            result = result.filter {
                $0.name.lowercased().contains(keyword) ||
                $0.location.lowercased().contains(keyword) ||
                ($0.barcode?.contains(keyword) ?? false)
            }
        }

        return result.sorted { $0.daysRemaining < $1.daysRemaining }
    }

    func filterCount(for filter: ItemListFilter) -> Int {
        switch filter {
        case .all: return allCount
        case .warning: return warningCount
        case .expired: return expiredCount
        }
    }
}
