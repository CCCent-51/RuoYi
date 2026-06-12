//
//  MyFirstAppApp.swift
//  MyFirstApp
//
//  Created by 常家腾 on 2026/6/11.
//

import SwiftUI

@main
struct MyFirstAppApp: App {
    @State private var tokenManager = TokenManager()
    @State private var userManager: UserManager
    @State private var itemStore = ItemStore.shared
    @State private var familyStore = FamilyStore.shared
    @State private var tabRouter = TabRouter()

    init() {
        let tokenManager = TokenManager()
        _tokenManager = State(initialValue: tokenManager)
        _userManager = State(initialValue: UserManager(tokenManager: tokenManager))
    }

    var body: some Scene {
        WindowGroup {
            RootView()
                .environment(tokenManager)
                .environment(userManager)
                .environment(itemStore)
                .environment(familyStore)
                .environment(tabRouter)
        }
    }
}
