//
//  AboutAppView.swift
//  MyFirstApp
//

import SwiftUI

struct AboutAppView: View {
    private let primaryBlue = Color(red: 0.22, green: 0.52, blue: 0.98)
    private let pageBackground = Color(red: 0.96, green: 0.97, blue: 0.99)
    private let cardRadius: CGFloat = 20

    private let techItems: [(label: String, value: String)] = [
        ("基础框架", "SwiftUI + Swift"),
        ("视觉标准", "Apple Human Interface Guideline"),
        ("排版布局", "SF Pro · Dynamic Type"),
        ("云备份网络", "Family Sandbox Sync Engine")
    ]

    var body: some View {
        ScrollView {
            VStack(spacing: 18) {
                brandingSection
                techMatrixCard
                developerNoteCard
                copyrightSection
            }
            .padding(.horizontal, 20)
            .padding(.top, 32)
            .padding(.bottom, 36)
        }
        .scrollBounceBehavior(.basedOnSize)
        .background(pageBackground.ignoresSafeArea())
        .navigationTitle("关于别过期啦 App")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar(.hidden, for: .tabBar)
    }

    // MARK: - Branding

    private var brandingSection: some View {
        VStack(spacing: 14) {
            AboutAppIconView()
                .shadow(color: primaryBlue.opacity(0.28), radius: 14, y: 8)

            Text("别过期啦")
                .font(.system(size: 28, weight: .bold))
                .foregroundStyle(Color(red: 0.04, green: 0.06, blue: 0.14))

            Text("VERSION 2.4.0 (STABLE APPLET BUILD)")
                .font(.system(size: 11, weight: .medium, design: .monospaced))
                .foregroundStyle(Color(red: 0.55, green: 0.58, blue: 0.62))
                .tracking(0.3)
        }
        .frame(maxWidth: .infinity)
        .padding(.bottom, 10)
    }

    // MARK: - Tech Matrix

    private var techMatrixCard: some View {
        VStack(alignment: .leading, spacing: 0) {
            Text("核心技术矩阵")
                .font(.system(size: 13))
                .foregroundStyle(Color(red: 0.55, green: 0.58, blue: 0.62))
                .padding(.bottom, 16)

            VStack(spacing: 0) {
                ForEach(Array(techItems.enumerated()), id: \.element.label) { index, item in
                    TechMatrixRow(label: item.label, value: item.value)

                    if index < techItems.count - 1 {
                        Divider()
                            .overlay(Color(red: 0.9, green: 0.91, blue: 0.93))
                            .padding(.vertical, 12)
                    }
                }
            }
        }
        .padding(20)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(aboutCardBackground(fill: .white))
    }

    // MARK: - Developer Note

    private var developerNoteCard: some View {
        VStack(alignment: .leading, spacing: 14) {
            HStack(spacing: 8) {
                Image(systemName: "shield")
                    .font(.system(size: 17, weight: .regular))
                    .foregroundStyle(primaryBlue)

                Text("开发者致谢声明")
                    .font(.system(size: 15, weight: .bold))
                    .foregroundStyle(Color(red: 0.06, green: 0.08, blue: 0.16))
            }

            Text("本产品为面向追求高标生活品质的 C 端消费人群打造的高保真交互型产品，提供极致视觉舒适度。如有适配或联合研发等合作需求，欢迎与我们联系。")
                .font(.system(size: 13))
                .foregroundStyle(Color(red: 0.32, green: 0.35, blue: 0.42))
                .lineSpacing(6)
                .fixedSize(horizontal: false, vertical: true)
        }
        .padding(20)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(
            aboutCardBackground(
                fill: Color(red: 0.94, green: 0.96, blue: 0.99),
                border: Color(red: 0.78, green: 0.82, blue: 0.88)
            )
        )
    }

    // MARK: - Copyright

    private var copyrightSection: some View {
        Text("© 2026 Xianqi Technology Inc.\nAll rights reserved.")
            .font(.system(size: 11, design: .monospaced))
            .foregroundStyle(Color(red: 0.6, green: 0.63, blue: 0.67))
            .multilineTextAlignment(.center)
            .lineSpacing(4)
            .frame(maxWidth: .infinity)
            .padding(.top, 12)
    }

    private func aboutCardBackground(
        fill: Color,
        border: Color = Color(red: 0.88, green: 0.9, blue: 0.93)
    ) -> some View {
        RoundedRectangle(cornerRadius: cardRadius, style: .continuous)
            .fill(fill)
            .overlay(
                RoundedRectangle(cornerRadius: cardRadius, style: .continuous)
                    .stroke(border, lineWidth: 1)
            )
            .shadow(color: .black.opacity(0.03), radius: 8, y: 3)
    }
}

// MARK: - App Icon

private struct AboutAppIconView: View {
    private let iconBlue = Color(red: 0.22, green: 0.52, blue: 0.98)

    var body: some View {
        ZStack {
            RoundedRectangle(cornerRadius: 22, style: .continuous)
                .fill(iconBlue)
                .frame(width: 96, height: 96)

            VStack(spacing: 0) {
                Ellipse()
                    .fill(Color.white.opacity(0.95))
                    .frame(width: 38, height: 10)
                    .offset(y: 2)

                ZStack(alignment: .bottom) {
                    RoundedRectangle(cornerRadius: 3, style: .continuous)
                        .stroke(Color.white.opacity(0.55), lineWidth: 2)
                        .background(
                            RoundedRectangle(cornerRadius: 3, style: .continuous)
                                .fill(Color.white.opacity(0.12))
                        )
                        .frame(width: 42, height: 48)

                    RoundedRectangle(cornerRadius: 2, style: .continuous)
                        .fill(
                            LinearGradient(
                                colors: [
                                    Color.white.opacity(0.98),
                                    Color.white.opacity(0.82)
                                ],
                                startPoint: .top,
                                endPoint: .bottom
                            )
                        )
                        .frame(width: 34, height: 34)
                        .padding(.bottom, 4)
                }
            }
            .offset(y: 4)
        }
    }
}

// MARK: - Tech Row

private struct TechMatrixRow: View {
    let label: String
    let value: String

    var body: some View {
        HStack(alignment: .firstTextBaseline, spacing: 12) {
            Text(label)
                .font(.system(size: 13))
                .foregroundStyle(Color(red: 0.5, green: 0.53, blue: 0.58))
                .frame(width: 76, alignment: .leading)

            Text(value)
                .font(.system(size: 13, weight: .semibold))
                .foregroundStyle(Color(red: 0.1, green: 0.12, blue: 0.18))
                .frame(maxWidth: .infinity, alignment: .leading)
                .fixedSize(horizontal: false, vertical: true)
        }
    }
}

#Preview {
    NavigationStack {
        AboutAppView()
    }
    .appPreviewEnvironments(loggedIn: true, completedOnboarding: true)
}
