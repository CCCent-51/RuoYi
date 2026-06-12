//
//  ScanViewModel.swift
//  MyFirstApp
//

import Foundation

@Observable
final class ScanViewModel {
    var scannedProduct: ScannedProduct?
    var alertMessage: String?
    var showAlert = false
    var isScannerActive = true
    var scanSessionID = 0

    private let quotaManager = ScanQuotaManager.shared

    var remainingScans: Int {
        quotaManager.remainingToday
    }

    func handleScan(code: String) {
        guard quotaManager.consumeScan() else {
            presentAlert("今日免费扫码次数已用完")
            isScannerActive = false
            return
        }

        scannedProduct = BarcodeProductLookup.lookup(barcode: code)
        isScannerActive = false
    }

    func simulateScan() {
        handleScan(code: BarcodeProductLookup.mockBarcode)
    }

    func resumeScanning() {
        scannedProduct = nil
        isScannerActive = true
        scanSessionID += 1
    }

    func handleScannerError(_ message: String) {
        presentAlert(message)
    }

    private func presentAlert(_ message: String) {
        alertMessage = message
        showAlert = true
    }
}
