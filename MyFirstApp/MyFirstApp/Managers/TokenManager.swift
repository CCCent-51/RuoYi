//
//  TokenManager.swift
//  MyFirstApp
//

import Foundation

@Observable
final class TokenManager {
    private(set) var accessToken: String?

    var isLoggedIn: Bool {
        guard let accessToken else { return false }
        return !accessToken.isEmpty
    }

    private let storage = StorageManager.shared
    private let tokenKey = "access_token"

    init() {
        accessToken = storage.string(forKey: tokenKey)
    }

    func saveToken(_ token: String) {
        accessToken = token
        storage.set(token, forKey: tokenKey)
    }

    func clearToken() {
        accessToken = nil
        storage.remove(forKey: tokenKey)
    }
}
