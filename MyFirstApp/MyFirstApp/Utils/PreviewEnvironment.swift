//
//  PreviewEnvironment.swift
//  MyFirstApp
//

import SwiftUI

enum PreviewEnvironment {
    /// 注入 App 所需的全部 Environment，避免 Preview 因缺少依赖崩溃
    @MainActor
    static func make(
        loggedIn: Bool = false,
        completedOnboarding: Bool = false
    ) -> (TokenManager, UserManager, ItemStore, FamilyStore, TabRouter) {
        let tokenManager = TokenManager()
        let userManager = UserManager(tokenManager: tokenManager)
        let itemStore = ItemStore.shared
        let familyStore = FamilyStore.shared
        let tabRouter = TabRouter()
        familyStore.members = FamilyMember.mockMembers

        if loggedIn {
            userManager.mockWeChatLogin()
            if completedOnboarding {
                userManager.completeOnboarding(notificationEnabled: false)
            }
        } else {
            // 清除模拟器残留登录态，避免 Preview 误进 MainTabView
            userManager.logout()
        }

        return (tokenManager, userManager, itemStore, familyStore, tabRouter)
    }
}

extension View {
    func appPreviewEnvironments(
        loggedIn: Bool = false,
        completedOnboarding: Bool = false
    ) -> some View {
        let env = PreviewEnvironment.make(
            loggedIn: loggedIn,
            completedOnboarding: completedOnboarding
        )
        return environment(env.0)
            .environment(env.1)
            .environment(env.2)
            .environment(env.3)
            .environment(env.4)
    }
}
