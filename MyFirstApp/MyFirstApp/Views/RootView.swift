//
//  RootView.swift
//  MyFirstApp
//

import SwiftUI

struct RootView: View {
    @Environment(UserManager.self) private var userManager

    var body: some View {
        Group {
            if !userManager.isLoggedIn {
                LoginView()
            } else if userManager.needsOnboarding {
                NotificationSettingView()
            } else {
                MainTabView()
            }
        }
        .animation(.easeInOut(duration: 0.3), value: userManager.isLoggedIn)
        .animation(.easeInOut(duration: 0.3), value: userManager.hasCompletedOnboarding)
    }
}

#Preview("登录页") {
    RootView()
        .appPreviewEnvironments()
}

#Preview("首页") {
    RootView()
        .appPreviewEnvironments(loggedIn: true, completedOnboarding: true)
}
