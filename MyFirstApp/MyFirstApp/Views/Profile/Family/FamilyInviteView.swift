//
//  FamilyInviteView.swift
//  MyFirstApp
//

import SwiftUI

struct FamilyInviteView: View {
    @Environment(FamilyStore.self) private var familyStore
    @Binding var path: NavigationPath

    @State private var copiedToast = false

    private let primaryBlue = Color(red: 0.2, green: 0.45, blue: 0.95)
    private let pageBackground = Color(red: 0.96, green: 0.97, blue: 0.99)
    private let purple = Color(red: 0.55, green: 0.35, blue: 0.85)
    private let cardRadius: CGFloat = 20

    var body: some View {
        ScrollView {
            VStack(spacing: 20) {
                inviteHeroCard
                stepsCard
                simulateButton
            }
            .padding(.horizontal, 20)
            .padding(.top, 12)
            .padding(.bottom, 32)
        }
        .scrollBounceBehavior(.basedOnSize)
        .background(pageBackground.ignoresSafeArea())
        .navigationTitle("发送家人邀请")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar(.hidden, for: .tabBar)
        .overlay(alignment: .top) {
            if copiedToast {
                copiedBanner
                    .transition(.move(edge: .top).combined(with: .opacity))
                    .padding(.top, 8)
            }
        }
        .animation(.spring(response: 0.35, dampingFraction: 0.8), value: copiedToast)
    }

    // MARK: - Hero Card

    private var inviteHeroCard: some View {
        VStack(spacing: 16) {
            Text("WECHAT FAMILY ACCESS")
                .font(.system(size: 10, weight: .bold))
                .foregroundStyle(Color(red: 0.75, green: 0.82, blue: 0.98))
                .tracking(1)

            ZStack {
                RoundedRectangle(cornerRadius: 14, style: .continuous)
                    .fill(.white.opacity(0.18))
                    .frame(width: 56, height: 56)

                Image(systemName: "person.2.fill")
                    .font(.system(size: 24))
                    .foregroundStyle(.white.opacity(0.9))
            }

            Text("\(familyStore.ownerName) 邀请您加入「别过期啦」")
                .font(.system(size: 17, weight: .bold))
                .foregroundStyle(.white)
                .multilineTextAlignment(.center)

            Text("一键同步保质期，全方位看护全家日常饮食")
                .font(.system(size: 12))
                .foregroundStyle(.white.opacity(0.75))
                .multilineTextAlignment(.center)

            HStack(spacing: 10) {
                Text(familyStore.inviteCode)
                    .font(.system(size: 14, weight: .bold, design: .monospaced))
                    .foregroundStyle(Color(red: 0.72, green: 0.82, blue: 0.98))
                    .lineLimit(1)
                    .minimumScaleFactor(0.8)

                Spacer(minLength: 0)

                Button(action: copyInviteCode) {
                    Text("复制印记")
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundStyle(.white)
                        .padding(.horizontal, 14)
                        .padding(.vertical, 8)
                        .background(
                            RoundedRectangle(cornerRadius: 10, style: .continuous)
                                .fill(primaryBlue)
                        )
                }
            }
            .padding(.horizontal, 14)
            .padding(.vertical, 12)
            .background(
                RoundedRectangle(cornerRadius: 14, style: .continuous)
                    .fill(Color.black.opacity(0.22))
            )
        }
        .padding(22)
        .frame(maxWidth: .infinity)
        .background(
            RoundedRectangle(cornerRadius: cardRadius, style: .continuous)
                .fill(
                    LinearGradient(
                        colors: [
                            Color(red: 0.48, green: 0.28, blue: 0.78),
                            Color(red: 0.62, green: 0.42, blue: 0.88)
                        ],
                        startPoint: .topLeading,
                        endPoint: .bottomTrailing
                    )
                )
                .shadow(color: purple.opacity(0.35), radius: 14, y: 8)
        )
    }

    // MARK: - Steps

    private var stepsCard: some View {
        VStack(alignment: .leading, spacing: 16) {
            Text("邀请入伙操作步骤：")
                .font(.system(size: 15, weight: .bold))
                .foregroundStyle(Color(red: 0.08, green: 0.1, blue: 0.18))

            InviteStepRow(
                index: 1,
                text: "一键复制口令：点上方的「复制印记」获得家庭口令令牌卡片。"
            )
            InviteStepRow(
                index: 2,
                text: "微信粘贴发送：直接在微信群里贴给老爸或者老妈。"
            )
            InviteStepRow(
                index: 3,
                text: "对方投屏扫码：对方点击微信链接或进入登门入伙页即可体验快速验证入场！"
            )
        }
        .padding(20)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(
            RoundedRectangle(cornerRadius: cardRadius, style: .continuous)
                .fill(.white)
                .shadow(color: .black.opacity(0.04), radius: 8, y: 3)
        )
    }

    // MARK: - Simulate

    private var simulateButton: some View {
        Button {
            path.append(ProfileRoute.joinFamily)
        } label: {
            Text("模拟新家人打开邀请，进入验证页进行验证 ->")
                .font(.system(size: 14, weight: .medium))
                .foregroundStyle(purple)
                .frame(maxWidth: .infinity)
                .frame(height: 50)
                .background(
                    RoundedRectangle(cornerRadius: 25, style: .continuous)
                        .fill(purple.opacity(0.08))
                        .overlay(
                            RoundedRectangle(cornerRadius: 25, style: .continuous)
                                .stroke(purple.opacity(0.35), lineWidth: 1)
                        )
                )
        }
        .buttonStyle(.plain)
    }

    private var copiedBanner: some View {
        HStack(spacing: 8) {
            Image(systemName: "doc.on.doc.fill")
                .foregroundStyle(primaryBlue)
            Text("口令已复制到剪贴板")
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

    private func copyInviteCode() {
        #if os(iOS)
        UIPasteboard.general.string = familyStore.inviteCode
        #endif
        copiedToast = true
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.5) {
            copiedToast = false
        }
    }
}

// MARK: - Step Row

private struct InviteStepRow: View {
    let index: Int
    let text: String

    var body: some View {
        HStack(alignment: .top, spacing: 12) {
            Text("\(index)")
                .font(.system(size: 12, weight: .bold))
                .foregroundStyle(Color(red: 0.45, green: 0.48, blue: 0.55))
                .frame(width: 22, height: 22)
                .background(
                    RoundedRectangle(cornerRadius: 6, style: .continuous)
                        .fill(Color(red: 0.94, green: 0.95, blue: 0.97))
                )

            Text(text)
                .font(.system(size: 13))
                .foregroundStyle(Color(red: 0.35, green: 0.38, blue: 0.45))
                .lineSpacing(4)
        }
    }
}

#Preview {
    NavigationStack {
        FamilyInviteView(path: .constant(NavigationPath()))
    }
    .appPreviewEnvironments(loggedIn: true, completedOnboarding: true)
}
