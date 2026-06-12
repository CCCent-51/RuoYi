//
//  User.swift
//  MyFirstApp
//

import Foundation

struct User: Codable, Identifiable, Equatable {
    let id: Int
    let username: String
    let nickname: String

    static let guest = User(id: 0, username: "guest", nickname: "游客")
}

struct LoginResponse: Codable {
    let token: String
    let user: User
}

struct Post: Codable, Identifiable {
    let id: Int
    let userId: Int
    let title: String
    let body: String
}
