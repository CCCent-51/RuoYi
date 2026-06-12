//
//  StorageManager.swift
//  MyFirstApp
//

import Foundation

final class StorageManager {
    static let shared = StorageManager()

    private let defaults = UserDefaults.standard

    private init() {}

    func set(_ value: String, forKey key: String) {
        defaults.set(value, forKey: key)
    }

    func string(forKey key: String) -> String? {
        defaults.string(forKey: key)
    }

    func setData(_ data: Data, forKey key: String) {
        defaults.set(data, forKey: key)
    }

    func data(forKey key: String) -> Data? {
        defaults.data(forKey: key)
    }

    func remove(forKey key: String) {
        defaults.removeObject(forKey: key)
    }
}
