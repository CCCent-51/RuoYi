//
//  APIError.swift
//  MyFirstApp
//

import Foundation

enum APIError: LocalizedError {
    case invalidURL
    case invalidResponse
    case unauthorized
    case serverError(statusCode: Int)
    case decodingFailed
    case invalidCredentials
    case networkError(Error)

    var errorDescription: String? {
        switch self {
        case .invalidURL:
            return "请求地址无效"
        case .invalidResponse:
            return "服务器响应异常"
        case .unauthorized:
            return "登录已过期，请重新登录"
        case .serverError(let code):
            return "服务器错误（\(code)）"
        case .decodingFailed:
            return "数据解析失败"
        case .invalidCredentials:
            return "用户名或密码不能为空"
        case .networkError(let error):
            return error.localizedDescription
        }
    }
}
