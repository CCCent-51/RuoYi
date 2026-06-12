//
//  ItemsView.swift
//  MyFirstApp
//

import SwiftUI

struct ItemsView: View {
    @Environment(ItemStore.self) private var itemStore
    @State private var viewModel = ItemsViewModel()
    @State private var showAddSheet = false
    @State private var selectedItem: ExpiryItem?

    private let primaryBlue = Color(red: 0.2, green: 0.45, blue: 0.95)

    var body: some View {
        NavigationStack {
            VStack(spacing: 0) {
                headerSection
                    .padding(.horizontal, 16)
                    .padding(.top, 8)
                    .padding(.bottom, 12)
                    .background(Color(red: 0.95, green: 0.96, blue: 0.98))

                ScrollView {
                    VStack(spacing: 14) {
                        searchBar
                        filterTabs
                        itemList
                    }
                    .padding(.horizontal, 16)
                    .padding(.bottom, 24)
                }
            }
            .background(Color(red: 0.95, green: 0.96, blue: 0.98).ignoresSafeArea())
            .navigationDestination(item: $selectedItem) { item in
                ItemDetailView(item: item)
            }
        }
        .sheet(isPresented: $showAddSheet) {
            AddItemView(prefill: itemStore.pendingAddPrefill, itemStore: itemStore)
                .environment(itemStore)
        }
        .onChange(of: itemStore.shouldShowAddSheet) { _, shouldShow in
            if shouldShow {
                showAddSheet = true
                itemStore.consumeAddSheetRequest()
            }
        }
        .onAppear {
            if itemStore.shouldShowAddSheet {
                showAddSheet = true
                itemStore.consumeAddSheetRequest()
            }
        }
        .onChange(of: itemStore.items.count) { _, _ in
            viewModel = ItemsViewModel(itemStore: itemStore)
        }
        .onChange(of: showAddSheet) { _, isShowing in
            if !isShowing {
                itemStore.pendingAddPrefill = nil
            }
        }
    }

    // MARK: - Header

    private var headerSection: some View {
        HStack(alignment: .top) {
            VStack(alignment: .leading, spacing: 4) {
                Text("COLLECTION")
                    .font(.system(size: 11, weight: .semibold))
                    .foregroundStyle(primaryBlue)
                    .tracking(0.5)

                Text("我的物品")
                    .font(.system(size: 28, weight: .bold))
                    .foregroundStyle(Color(red: 0.08, green: 0.1, blue: 0.18))
            }

            Spacer()

            Button { showAddSheet = true } label: {
                Image(systemName: "plus")
                    .font(.system(size: 18, weight: .bold))
                    .foregroundStyle(.white)
                    .frame(width: 44, height: 44)
                    .background(Circle().fill(primaryBlue))
                    .shadow(color: primaryBlue.opacity(0.35), radius: 8, y: 4)
            }
        }
    }

    // MARK: - Search

    private var searchBar: some View {
        HStack(spacing: 10) {
            Image(systemName: "magnifyingglass")
                .foregroundStyle(.secondary)

            TextField("搜索物品名、条码或存放位置...", text: $viewModel.searchText)
                .font(.system(size: 15))
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 12)
        .background(
            RoundedRectangle(cornerRadius: 14, style: .continuous)
                .fill(.white)
        )
    }

    // MARK: - Filters

    private var filterTabs: some View {
        HStack(spacing: 10) {
            ForEach(ItemListFilter.allCases) { filter in
                FilterPill(
                    title: filter.rawValue,
                    count: viewModel.filterCount(for: filter),
                    isSelected: viewModel.selectedFilter == filter,
                    primaryBlue: primaryBlue
                ) {
                    viewModel.selectedFilter = filter
                }
            }
            Spacer()
        }
    }

    // MARK: - List

    private var itemList: some View {
        LazyVStack(spacing: 10) {
            if viewModel.filteredItems.isEmpty {
                ContentUnavailableView(
                    "暂无物品",
                    systemImage: "tray",
                    description: Text("点击右上角 + 添加物品")
                )
                .padding(.top, 40)
            } else {
                ForEach(viewModel.filteredItems) { item in
                    Button {
                        selectedItem = item
                    } label: {
                        ItemListCard(item: item)
                    }
                    .buttonStyle(.plain)
                }
            }
        }
    }
}

// MARK: - Filter Pill

private struct FilterPill: View {
    let title: String
    let count: Int
    let isSelected: Bool
    let primaryBlue: Color
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text("\(title) (\(count))")
                .font(.system(size: 13, weight: .medium))
                .foregroundStyle(isSelected ? Color(red: 0.1, green: 0.12, blue: 0.2) : .secondary)
                .padding(.horizontal, 14)
                .padding(.vertical, 8)
                .background(
                    Capsule()
                        .fill(isSelected ? .white : Color(red: 0.9, green: 0.93, blue: 0.97))
                        .shadow(color: isSelected ? .black.opacity(0.06) : .clear, radius: 4, y: 2)
                )
        }
        .buttonStyle(.plain)
    }
}

// MARK: - Item Card

private struct ItemListCard: View {
    let item: ExpiryItem

    var body: some View {
        HStack(spacing: 14) {
            ZStack {
                Circle()
                    .fill(.white.opacity(0.8))
                    .frame(width: 52, height: 52)

                Text(item.emoji)
                    .font(.system(size: 28))
            }

            VStack(alignment: .leading, spacing: 5) {
                Text(item.name)
                    .font(.system(size: 16, weight: .semibold))
                    .foregroundStyle(Color(red: 0.1, green: 0.12, blue: 0.2))

                Text(item.subtitle)
                    .font(.system(size: 12))
                    .foregroundStyle(.secondary)
                    .lineLimit(2)
            }

            Spacer(minLength: 8)

            Text(item.listBadgeText)
                .font(.system(size: 11, weight: .bold))
                .foregroundStyle(item.status.color)
                .padding(.horizontal, 10)
                .padding(.vertical, 6)
                .background(
                    Capsule()
                        .fill(item.status.badgeBackground)
                )
        }
        .padding(14)
        .background(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .fill(item.status.cardBackground)
        )
    }
}

#Preview {
    ItemsView()
        .environment(ItemStore.shared)
}
