//
//  APIConfig.swift
//  MyFirstApp
//

import Foundation

enum APIConfig: Sendable {
    /// 业务接口基础地址，上线前请替换为真实地址
    nonisolated static let baseURL = "https://jsonplaceholder.typicode.com"

    /// 登录等鉴权接口基础地址（示例，请替换）
    nonisolated static let authBaseURL = "https://your-api.example.com"

    enum Endpoint: Sendable {
        nonisolated static let posts = "/posts"
        nonisolated static let login = "/auth/login"
    }
}
