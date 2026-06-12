//
//  ScannedProduct.swift
//  MyFirstApp
//

import Foundation

struct ScannedProduct: Identifiable, Equatable {
    let id = UUID()
    let barcode: String
    let name: String
    let emoji: String
    let category: ExpiryCategory
}
