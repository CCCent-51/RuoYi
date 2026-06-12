//
//  JoinFamilyView.swift
//  MyFirstApp
//

import SwiftUI

struct JoinFamilyView: View {
    @Environment(\.dismiss) private var dismiss
    @Environment(FamilyStore.self) private var familyStore

    @State private var showSuccessToast = false

    private let primaryBlue = Color(red: 0.2, green: 0.45, blue: 0.95)
    private let pageBackground = Color(red: 0.96, green: 0.97, blue: 0.99)
    private let codePurple = Color(red: 0.45, green: 0.38, blue: 0.82)
    private let cardRadius: CGFloat = 18

    var body: some View {
        VStack(spacing: 0) {
            ScrollView {
                VStack(spacing: 24) {
                    heroSection
                    verificationCard
                }
                .padding(.horizontal, 20)
                .padding(.top, 28)
                .padding(.bottom, 24)
            }
            .scrollBounceBehavior(.basedOnSize)

            actionSection
                .padding(.horizontal, 20)
                .padding(.top, 8)
                .padding(.bottom, 24)
                .background(pageBackground)
        }
        .background(pageBackground.ignoresSafeArea())
        .navigationTitle("入伙授权校验")
        .navigationBarTitleDisplayMode(.inline)
        .navigationBarBackButtonHidden(true)
        .toolbar(.hidden, for: .tabBar)
        .toolbar {
            ToolbarItem(placement: .topBarLeading) {
                Button("取消") { dismiss() }
                    .foregroundStyle(primaryBlue)
            }
        }
        .overlay(alignment: .top) {
            if showSuccessToast {
                joinSuccessBanner
                    .transition(.move(edge: .top).combined(with: .opacity))
                    .padding(.top, 8)
            }
        }
        .animation(.spring(response: 0.35, dampingFraction: 0.8), value: showSuccessToast)
    }

    // MARK: - Hero

    private var heroSection: some View {
        VStack(spacing: 14) {
            ZStack {
                Circle()
                    .fill(
                        LinearGradient(
                            colors: [
                                Color(red: 0.35, green: 0.62, blue: 0.98),
                                Color(red: 0.55, green: 0.78, blue: 0.98)
                            ],
                            startPoint: .topLeading,
                            endPoint: .bottomTrailing
                        )
                    )
                    .frame(width: 88, height: 88)
                    .shadow(color: primaryBlue.opacity(0.25), radius: 12, y: 6)

                Text("🤝")
                    .font(.system(size: 40))
            }

            Text("验证家庭共享密钥")
                .font(.system(size: 20, weight: .bold))
                .foregroundStyle(Color(red: 0.08, green: 0.12, blue: 0.28))

            Text("正在进入\(familyStore.ownerName)的家庭协作环境")
                .font(.system(size: 13))
                .foregroundStyle(.secondary)
        }
        .frame(maxWidth: .infinity)
    }

    // MARK: - Verification Card

    private var verificationCard: some View {
        VStack(alignment: .leading, spacing: 16) {
            Text("微信专属邀请口令")
                .font(.system(size: 13))
                .foregroundStyle(.secondary)

            Text(familyStore.inviteCode)
                .font(.system(size: 22, weight: .bold, design: .monospaced))
                .foregroundStyle(codePurple)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 18)
                .background(
                    RoundedRectangle(cornerRadius: 14, style: .continuous)
                        .fill(Color(red: 0.94, green: 0.95, blue: 0.97))
                )

            Text("* 验证通过后您将立刻获得家庭物品共同查阅、新增及到期共同推送的完整保质期看护特权。")
                .font(.system(size: 12))
                .foregroundStyle(.secondary)
                .lineSpacing(4)
        }
        .padding(20)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(
            RoundedRectangle(cornerRadius: cardRadius, style: .continuous)
                .fill(.white)
                .shadow(color: .black.opacity(0.05), radius: 10, y: 4)
        )
    }

    // MARK: - Actions

    private var actionSection: some View {
        VStack(spacing: 16) {
            Button(action: confirmJoin) {
                HStack(spacing: 8) {
                    Image(systemName: "person.badge.plus")
                    Text("确认无误，加盟联看护")
                }
                .font(.system(size: 17, weight: .semibold))
                .foregroundStyle(.white)
                .frame(maxWidth: .infinity)
                .frame(height: 52)
                .background(
                    RoundedRectangle(cornerRadius: 26, style: .continuous)
                        .fill(primaryBlue)
                        .shadow(color: primaryBlue.opacity(0.3), radius: 10, y: 4)
                )
            }

            Button(action: { dismiss() }) {
                Text("回大本营先转一转")
                    .font(.system(size: 14))
                    .foregroundStyle(primaryBlue.opacity(0.75))
            }
            .buttonStyle(.plain)
        }
    }

    private var joinSuccessBanner: some View {
        HStack(spacing: 8) {
            Image(systemName: "checkmark.circle.fill")
                .foregroundStyle(Color(red: 0.18, green: 0.68, blue: 0.42))
            Text("验证成功，欢迎加入家庭协作")
                .font(.system(size: 14, weight: .medium))
        }
        .foregroundStyle(Color(red: 0.08, green: 0.1, blue: 0.18))
        .padding(.horizontal, 16)
        .padding(.vertical, 10)
        .background(
            Capsule()
                .fill(.white)
                .shadow(color: .black.opacity(0.08), radius: 8, y: 4)
        )
    }

    private func confirmJoin() {
        // TODO: 接入后端验证邀请口令并加入家庭
        showSuccessToast = true
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.4) {
            showSuccessToast = false
            dismiss()
        }
    }
}

#Preview {
    NavigationStack {
        JoinFamilyView()
    }
    .appPreviewEnvironments(loggedIn: true, completedOnboarding: true)
}
