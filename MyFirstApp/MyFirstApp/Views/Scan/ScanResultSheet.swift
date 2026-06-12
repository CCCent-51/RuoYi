//
//  ScanResultSheet.swift
//  MyFirstApp
//

import SwiftUI

struct ScanResultSheet: View {
    let product: ScannedProduct
    let onContinue: () -> Void
    let onAdd: () -> Void

    var body: some View {
        VStack(spacing: 24) {
            Text("识别成功")
                .font(.title2.bold())

            VStack(spacing: 12) {
                Text(product.emoji)
                    .font(.system(size: 56))

                Text(product.name)
                    .font(.title3.bold())

                Text("条码 \(product.barcode)")
                    .font(.subheadline)
                    .foregroundStyle(.secondary)

                Text(product.category.rawValue)
                    .font(.caption)
                    .foregroundStyle(product.category.color)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 4)
                    .background(Capsule().fill(product.category.color.opacity(0.12)))
            }
            .padding()
            .frame(maxWidth: .infinity)
            .background(
                RoundedRectangle(cornerRadius: 16, style: .continuous)
                    .fill(Color(red: 0.96, green: 0.97, blue: 0.99))
            )

            VStack(spacing: 12) {
                Button(action: onAdd) {
                    Text("添加到物品")
                        .font(.headline)
                        .foregroundStyle(.white)
                        .frame(maxWidth: .infinity)
                        .frame(height: 48)
                        .background(
                            RoundedRectangle(cornerRadius: 24, style: .continuous)
                                .fill(Color(red: 0.2, green: 0.45, blue: 0.95))
                        )
                }

                Button("继续扫码", action: onContinue)
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
            }
        }
        .padding(24)
        .presentationDetents([.medium])
        .presentationDragIndicator(.visible)
    }
}

#Preview {
    ScanResultSheet(
        product: ScannedProduct(
            barcode: "6901234567890",
            name: "明治酸奶 450g",
            emoji: "🥛",
            category: .food
        ),
        onContinue: {},
        onAdd: {}
    )
}
