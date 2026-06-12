//
//  AuthService.swift
//  MyFirstApp
//

import Foundation

struct LoginRequest: Encodable {
    let username: String
    let password: String
}

final class AuthService {
    /// 模拟登录接口，接入真实后端时替换为 NetworkManager 请求
    func login(username: String, password: String) async throws -> LoginResponse {
        guard !username.isEmpty, !password.isEmpty else {
            throw APIError.invalidCredentials
        }

        try await Task.sleep(for: .milliseconds(600))

        // 接入真实 API 时改为：
        // return try await NetworkManager.shared.request(
        //     baseURL: APIConfig.authBaseURL,
        //     path: APIConfig.Endpoint.login,
        //     method: .post,
        //     body: LoginRequest(username: username, password: password),
        //     requiresAuth: false,
        //     tokenManager: tokenManager
        // )

        return LoginResponse(
            token: "mock_token_\(UUID().uuidString)",
            user: User(
                id: 1,
                username: username,
                nickname: username
            )
        )
    }
}
