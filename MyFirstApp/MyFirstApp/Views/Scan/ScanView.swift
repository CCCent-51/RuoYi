//
//  ScanView.swift
//  MyFirstApp
//

import SwiftUI

struct ScanView: View {
    var onClose: () -> Void = {}
    var onAddToItems: () -> Void = {}

    @Environment(ItemStore.self) private var itemStore
    @State private var viewModel = ScanViewModel()
    @State private var scanLineOffset: CGFloat = -80

    private let scanBlue = Color(red: 0.2, green: 0.55, blue: 1.0)

    var body: some View {
        ZStack {
            Color.black.ignoresSafeArea()

            VStack(spacing: 0) {
                topBar
                    .padding(.horizontal, 20)
                    .padding(.top, 8)

                VStack(spacing: 10) {
                    Text("对焦条形码")
                        .font(.system(size: 26, weight: .bold))
                        .foregroundStyle(.white)

                    Text("将产品条形码保持在扫码框内")
                        .font(.system(size: 14))
                        .foregroundStyle(.white.opacity(0.55))
                }
                .padding(.top, 28)
                .padding(.bottom, 24)

                viewfinder
                    .padding(.horizontal, 28)

                Text("支持常见商品条码，自动识别名称")
                    .font(.system(size: 13))
                    .foregroundStyle(.white.opacity(0.55))
                    .padding(.top, 20)

                Spacer()
            }
        }
        .onAppear {
            viewModel.isScannerActive = true
            startScanLineAnimation()
        }
        .onDisappear {
            viewModel.isScannerActive = false
        }
        .alert("提示", isPresented: $viewModel.showAlert) {
            Button("知道了", role: .cancel) {}
        } message: {
            Text(viewModel.alertMessage ?? "")
        }
        .sheet(item: $viewModel.scannedProduct) { product in
            ScanResultSheet(
                product: product,
                onContinue: { viewModel.resumeScanning() },
                onAdd: {
                    itemStore.openAddFromScan(product)
                    viewModel.resumeScanning()
                    onAddToItems()
                }
            )
        }
    }

    // MARK: - Top Bar

    private var topBar: some View {
        HStack {
            HStack(spacing: 8) {
                Circle()
                    .fill(Color(red: 0.2, green: 0.85, blue: 0.45))
                    .frame(width: 8, height: 8)

                Text("今日剩余免费扫码：\(viewModel.remainingScans) 次")
                    .font(.system(size: 13, weight: .medium))
                    .foregroundStyle(.white.opacity(0.9))
            }
            .padding(.horizontal, 14)
            .padding(.vertical, 8)
            .background(Capsule().fill(Color.white.opacity(0.12)))

            Spacer()

            Button(action: onClose) {
                Image(systemName: "xmark")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundStyle(.white.opacity(0.9))
                    .frame(width: 36, height: 36)
                    .background(Circle().fill(Color.white.opacity(0.12)))
            }
        }
    }

    // MARK: - Viewfinder

    private var viewfinder: some View {
        ZStack {
            RoundedRectangle(cornerRadius: 20, style: .continuous)
                .fill(Color(red: 0.12, green: 0.12, blue: 0.14))

            BarcodeScannerView(
                isActive: viewModel.isScannerActive,
                onScan: { code in viewModel.handleScan(code: code) },
                onError: { message in viewModel.handleScannerError(message) }
            )
            .id(viewModel.scanSessionID)
            .clipShape(RoundedRectangle(cornerRadius: 20, style: .continuous))

            // 遮罩与取景框角标
            RoundedRectangle(cornerRadius: 20, style: .continuous)
                .fill(Color.black.opacity(0.15))

            cornerBrackets

            // 扫描线
            Rectangle()
                .fill(
                    LinearGradient(
                        colors: [scanBlue.opacity(0), scanBlue, scanBlue.opacity(0)],
                        startPoint: .leading,
                        endPoint: .trailing
                    )
                )
                .frame(height: 2)
                .shadow(color: scanBlue.opacity(0.8), radius: 6)
                .offset(y: scanLineOffset)
                .opacity(viewModel.isScannerActive ? 1 : 0)

            VStack(spacing: 16) {
                Spacer()

                Image(systemName: "camera")
                    .font(.system(size: 36))
                    .foregroundStyle(.white.opacity(0.25))

                Text("将产品条形码放入取景框内")
                    .font(.system(size: 14))
                    .foregroundStyle(.white.opacity(0.45))

                Button(action: { viewModel.simulateScan() }) {
                    Text("点击取景框模拟扫描 ⚡")
                        .font(.system(size: 13, weight: .medium))
                        .foregroundStyle(scanBlue)
                        .padding(.horizontal, 16)
                        .padding(.vertical, 8)
                        .background(
                            Capsule()
                                .fill(scanBlue.opacity(0.15))
                        )
                }
                .padding(.bottom, 20)
            }
        }
        .frame(height: 380)
        .clipShape(RoundedRectangle(cornerRadius: 20, style: .continuous))
    }

    private var cornerBrackets: some View {
        GeometryReader { geo in
            let length: CGFloat = 22
            let thickness: CGFloat = 3
            let inset: CGFloat = 16

            ZStack {
                // 左上
                bracket(length: length, thickness: thickness)
                    .position(x: inset + length / 2, y: inset + length / 2)

                // 右上
                bracket(length: length, thickness: thickness)
                    .rotationEffect(.degrees(90))
                    .position(x: geo.size.width - inset - length / 2, y: inset + length / 2)

                // 左下
                bracket(length: length, thickness: thickness)
                    .rotationEffect(.degrees(-90))
                    .position(x: inset + length / 2, y: geo.size.height - inset - length / 2)

                // 右下
                bracket(length: length, thickness: thickness)
                    .rotationEffect(.degrees(180))
                    .position(x: geo.size.width - inset - length / 2, y: geo.size.height - inset - length / 2)
            }
        }
    }

    private func bracket(length: CGFloat, thickness: CGFloat) -> some View {
        Path { path in
            path.move(to: CGPoint(x: 0, y: length))
            path.addLine(to: CGPoint(x: 0, y: 0))
            path.addLine(to: CGPoint(x: length, y: 0))
        }
        .stroke(scanBlue, style: StrokeStyle(lineWidth: thickness, lineCap: .round))
        .frame(width: length, height: length)
    }

    private func startScanLineAnimation() {
        scanLineOffset = -120
        withAnimation(.easeInOut(duration: 2.0).repeatForever(autoreverses: true)) {
            scanLineOffset = 120
        }
    }
}

#Preview {
    ScanView()
}
