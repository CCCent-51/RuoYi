//
//  MembershipUpgradeView.swift
//  MyFirstApp
//

import SwiftUI

struct MembershipUpgradeView: View {
    @Binding var path: NavigationPath

    @State private var selectedPlan: MembershipPlan = .monthly

    private let primaryBlue = Color(red: 0.2, green: 0.45, blue: 0.95)
    private let gold = Color(red: 0.95, green: 0.78, blue: 0.35)

    private let privileges: [MembershipPrivilege] = [
        MembershipPrivilege(icon: "person.3.fill", title: "8席家人终身席位", subtitle: "微信分享与数据同步"),
        MembershipPrivilege(icon: "camera.fill", title: "每日无限扫码收录", subtitle: "解除每日 10 次扫码限制"),
        MembershipPrivilege(icon: "shippingbox.fill", title: "大容量：40+ 件在库储备", subtitle: "冰箱、卧室等多场景收纳"),
        MembershipPrivilege(icon: "bell.badge.fill", title: "微信服务号临期多轮播报", subtitle: "14 / 7 / 3 / 0 天提醒")
    ]

    var body: some View {
        ScrollView {
            VStack(spacing: 20) {
                heroCard
                privilegesSection
                planSection
                unlockButton
            }
            .padding(.horizontal, 20)
            .padding(.top, 8)
            .padding(.bottom, 32)
        }
        .scrollBounceBehavior(.basedOnSize)
        .background(Color(red: 0.96, green: 0.97, blue: 0.99).ignoresSafeArea())
        .navigationTitle("升级钻石家庭卡")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar(.hidden, for: .tabBar)
    }

    // MARK: - Hero

    private var heroCard: some View {
        VStack(spacing: 14) {
            Text("APPLE FITNESS+ STYLE PREMIUM")
                .font(.system(size: 9, weight: .bold))
                .foregroundStyle(gold.opacity(0.9))
                .tracking(1)

            Image(systemName: "crown")
                .font(.system(size: 36))
                .foregroundStyle(gold)

            Text("鲜期大家庭卡")
                .font(.system(size: 24, weight: .bold))
                .foregroundStyle(gold)

            Text("解锁 8 位家庭成员席位，高德地图共享定位，微信 24h 服务号无限高频通知。")
                .font(.system(size: 12))
                .foregroundStyle(.white.opacity(0.75))
                .multilineTextAlignment(.center)
                .lineSpacing(4)
        }
        .padding(24)
        .frame(maxWidth: .infinity)
        .background(
            RoundedRectangle(cornerRadius: 22, style: .continuous)
                .fill(
                    LinearGradient(
                        colors: [
                            Color(red: 0.12, green: 0.14, blue: 0.22),
                            Color(red: 0.08, green: 0.09, blue: 0.16)
                        ],
                        startPoint: .topLeading,
                        endPoint: .bottomTrailing
                    )
                )
                .overlay(
                    RoundedRectangle(cornerRadius: 22, style: .continuous)
                        .stroke(gold.opacity(0.35), lineWidth: 1)
                )
                .shadow(color: gold.opacity(0.2), radius: 16, y: 8)
        )
    }

    // MARK: - Privileges

    private var privilegesSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("钻石特权看这里")
                .font(.system(size: 13))
                .foregroundStyle(.secondary)
                .padding(.leading, 4)

            VStack(spacing: 10) {
                ForEach(privileges) { item in
                    HStack(alignment: .top, spacing: 14) {
                        Image(systemName: item.icon)
                            .font(.system(size: 18))
                            .foregroundStyle(primaryBlue)
                            .frame(width: 28)

                        VStack(alignment: .leading, spacing: 4) {
                            Text(item.title)
                                .font(.system(size: 15, weight: .semibold))
                                .foregroundStyle(Color(red: 0.08, green: 0.1, blue: 0.18))

                            Text(item.subtitle)
                                .font(.system(size: 12))
                                .foregroundStyle(.secondary)
                        }

                        Spacer()
                    }
                    .padding(14)
                    .background(
                        RoundedRectangle(cornerRadius: 16, style: .continuous)
                            .fill(.white)
                            .shadow(color: .black.opacity(0.04), radius: 6, y: 2)
                    )
                }
            }
        }
    }

    // MARK: - Plans

    private var planSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("套餐选择")
                .font(.system(size: 15, weight: .semibold))
                .padding(.leading, 4)

            HStack(alignment: .top, spacing: 10) {
                ForEach(MembershipPlan.all) { plan in
                    PlanCard(plan: plan, isSelected: selectedPlan == plan) {
                        withAnimation(.spring(response: 0.38, dampingFraction: 0.72)) {
                            selectedPlan = plan
                        }
                    }
                }
            }
            .sensoryFeedback(.selection, trigger: selectedPlan.id)
        }
    }

    // MARK: - CTA

    private var unlockButton: some View {
        Button {
            path.append(ProfileRoute.payment(selectedPlan))
        } label: {
            HStack(spacing: 8) {
                Image(systemName: "creditcard.fill")
                Text("立即解锁钻石服务")
                Text(selectedPlan.price)
                    .font(.system(size: 14, weight: .bold))
                    .padding(.horizontal, 10)
                    .padding(.vertical, 4)
                    .background(Capsule().fill(.white.opacity(0.22)))
            }
            .font(.system(size: 17, weight: .semibold))
            .foregroundStyle(.white)
            .frame(maxWidth: .infinity)
            .frame(height: 52)
            .background(
                RoundedRectangle(cornerRadius: 26, style: .continuous)
                    .fill(primaryBlue)
                    .shadow(color: primaryBlue.opacity(0.35), radius: 10, y: 4)
            )
        }
        .padding(.top, 4)
        .animation(.spring(response: 0.38, dampingFraction: 0.72), value: selectedPlan.id)
    }
}

// MARK: - Plan Card

private struct PlanCard: View {
    let plan: MembershipPlan
    let isSelected: Bool
    let action: () -> Void

    private let gold = Color(red: 0.95, green: 0.78, blue: 0.35)

    var body: some View {
        Button(action: action) {
            VStack(spacing: 8) {
                if plan.isRecommended {
                    Text("推荐")
                        .font(.system(size: 10, weight: .bold))
                        .foregroundStyle(.white)
                        .padding(.horizontal, 8)
                        .padding(.vertical, 3)
                        .background(Capsule().fill(gold))
                        .scaleEffect(isSelected ? 1.08 : 1.0)
                } else {
                    Color.clear.frame(height: 18)
                }

                Text(plan.title)
                    .font(.system(size: 12, weight: isSelected ? .semibold : .medium))
                    .foregroundStyle(Color(red: 0.2, green: 0.22, blue: 0.28))

                Text(plan.price)
                    .font(.system(size: isSelected ? 22 : 20, weight: .bold))
                    .foregroundStyle(Color(red: 0.08, green: 0.1, blue: 0.18))
                    .contentTransition(.numericText())

                Text(plan.subtitle)
                    .font(.system(size: 10))
                    .foregroundStyle(.secondary)
                    .multilineTextAlignment(.center)
                    .lineLimit(2)
                    .frame(height: 28)
            }
            .padding(.horizontal, 8)
            .padding(.vertical, 12)
            .frame(maxWidth: .infinity)
            .background(
                RoundedRectangle(cornerRadius: 14, style: .continuous)
                    .fill(isSelected ? gold.opacity(0.08) : .white)
            )
            .overlay(
                RoundedRectangle(cornerRadius: 14, style: .continuous)
                    .stroke(
                        isSelected ? gold : Color.gray.opacity(0.15),
                        lineWidth: isSelected ? 2.5 : 1
                    )
            )
            .shadow(
                color: isSelected ? gold.opacity(0.35) : .black.opacity(0.04),
                radius: isSelected ? 12 : 4,
                y: isSelected ? 6 : 2
            )
        }
        .buttonStyle(PlanCardPressStyle())
        .scaleEffect(isSelected ? 1.04 : 1.0)
        .zIndex(isSelected ? 1 : 0)
        .animation(.spring(response: 0.38, dampingFraction: 0.72), value: isSelected)
    }
}

private struct PlanCardPressStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .scaleEffect(configuration.isPressed ? 0.96 : 1.0)
            .animation(.easeOut(duration: 0.14), value: configuration.isPressed)
    }
}

#Preview {
    NavigationStack {
        MembershipUpgradeView(path: .constant(NavigationPath()))
    }
}
