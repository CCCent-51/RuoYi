//
//  UserManager.swift
//  MyFirstApp
//

import Foundation

@Observable
final class UserManager {
    private(set) var currentUser: User?
    private(set) var hasCompletedOnboarding = false
    private(set) var notificationEnabled = false

    var isLoggedIn: Bool {
        tokenManager.isLoggedIn
    }

    var needsOnboarding: Bool {
        isLoggedIn && !hasCompletedOnboarding
    }

    private let tokenManager: TokenManager
    private let authService = AuthService()
    private let storage = StorageManager.shared
    private let userKey = "current_user"
    private let onboardingKey = "has_completed_onboarding"
    private let notificationKey = "notification_enabled"

    init(tokenManager: TokenManager) {
        self.tokenManager = tokenManager
        loadStoredUser()
        loadOnboardingState()
    }

    func login(username: String, password: String) async throws {
        let response = try await authService.login(username: username, password: password)
        tokenManager.saveToken(response.token)
        currentUser = response.user
        saveUser(response.user)
    }

    /// 模拟微信登录，接入后端后替换为真实授权流程
    func mockWeChatLogin() {
        tokenManager.saveToken("mock_wechat_token_\(UUID().uuidString)")
        let user = User(id: 1, username: "xiaoming", nickname: "小明")
        currentUser = user
        saveUser(user)
        hasCompletedOnboarding = false
        storage.remove(forKey: onboardingKey)
    }

    /// 更新微信推送开关状态
    func updateNotificationEnabled(_ enabled: Bool) {
        notificationEnabled = enabled
        storage.set(enabled ? "1" : "0", forKey: notificationKey)
    }

    /// 完成入户引导（通知设置页），进入首页
    func completeOnboarding(notificationEnabled: Bool) {
        self.notificationEnabled = notificationEnabled
        hasCompletedOnboarding = true
        storage.set(notificationEnabled ? "1" : "0", forKey: notificationKey)
        storage.set("1", forKey: onboardingKey)
    }

    func logout() {
        tokenManager.clearToken()
        currentUser = nil
        hasCompletedOnboarding = false
        notificationEnabled = false
        storage.remove(forKey: userKey)
        storage.remove(forKey: onboardingKey)
        storage.remove(forKey: notificationKey)
    }

    private func loadStoredUser() {
        guard tokenManager.isLoggedIn,
              let data = storage.data(forKey: userKey),
              let user = try? JSONDecoder().decode(User.self, from: data) else {
            return
        }
        currentUser = user
    }

    private func saveUser(_ user: User) {
        guard let data = try? JSONEncoder().encode(user) else { return }
        storage.setData(data, forKey: userKey)
    }

    private func loadOnboardingState() {
        hasCompletedOnboarding = storage.string(forKey: onboardingKey) == "1"
        notificationEnabled = storage.string(forKey: notificationKey) == "1"
    }
}
