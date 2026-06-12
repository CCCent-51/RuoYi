//
//  MainTabView.swift
//  MyFirstApp
//

import SwiftUI

struct MainTabView: View {
    @Environment(ItemStore.self) private var itemStore
    @Environment(TabRouter.self) private var tabRouter

    var body: some View {
        @Bindable var tabRouter = tabRouter

        TabView(selection: $tabRouter.selectedTab) {
            HomeView()
                .tabItem {
                    Label("首页", systemImage: "sparkles")
                }
                .tag(0)

            ScanView(
                onClose: { tabRouter.selectedTab = 0 },
                onAddToItems: { tabRouter.selectedTab = 2 }
            )
                .tabItem {
                    Label("扫码", systemImage: "barcode.viewfinder")
                }
                .tag(1)

            ItemsView()
                .tabItem {
                    Label("物品", systemImage: "list.clipboard.fill")
                }
                .tag(2)

            ProfileView()
                .tabItem {
                    Label("我的", systemImage: "person.fill")
                }
                .tag(3)
        }
        .tint(Color(red: 0.2, green: 0.45, blue: 0.95))
        .onChange(of: itemStore.shouldSwitchToItemsTab) { _, shouldSwitch in
            if shouldSwitch {
                tabRouter.selectedTab = 2
                itemStore.consumeTabSwitchRequest()
            }
        }
    }
}

#Preview {
    MainTabView()
        .appPreviewEnvironments(loggedIn: true, completedOnboarding: true)
}
