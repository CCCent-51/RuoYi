//
//  MembershipPaymentView.swift
//  MyFirstApp
//

import SwiftUI

struct MembershipPaymentView: View {
    @Environment(\.dismiss) private var dismiss
    @Binding var path: NavigationPath

    let plan: MembershipPlan

    private let wechatGreen = Color(red: 0.13, green: 0.75, blue: 0.38)
    private let primaryBlue = Color(red: 0.2, green: 0.45, blue: 0.95)

    var body: some View {
        ScrollView {
            VStack(spacing: 24) {
                amountSection
                orderCard
                payButton
                disclaimer
            }
            .padding(.horizontal, 20)
            .padding(.top, 24)
            .padding(.bottom, 32)
        }
        .scrollBounceBehavior(.basedOnSize)
        .background(Color(red: 0.96, green: 0.97, blue: 0.99).ignoresSafeArea())
        .navigationTitle("微信安全支付")
        .navigationBarTitleDisplayMode(.inline)
        .navigationBarBackButtonHidden(true)
        .toolbar(.hidden, for: .tabBar)
        .toolbar {
            ToolbarItem(placement: .topBarLeading) {
                Button("取消") { dismiss() }
                    .foregroundStyle(primaryBlue)
            }
        }
    }

    private var amountSection: some View {
        VStack(spacing: 12) {
            Text("应付账单总额")
                .font(.system(size: 13))
                .foregroundStyle(.secondary)

            Text(plan.price)
                .font(.system(size: 42, weight: .bold))
                .foregroundStyle(Color(red: 0.06, green: 0.08, blue: 0.14))

            Text(plan.badge)
                .font(.system(size: 12, weight: .medium))
                .foregroundStyle(primaryBlue)
                .padding(.horizontal, 12)
                .padding(.vertical, 6)
                .background(Capsule().fill(primaryBlue.opacity(0.1)))
        }
    }

    private var orderCard: some View {
        VStack(spacing: 0) {
            Text("订单详情")
                .font(.system(size: 12))
                .foregroundStyle(.secondary)
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(.bottom, 14)

            PaymentDetailRow(title: "应用服务", value: "别过期啦 (Apple Pro)")
            divider
            PaymentDetailRow(title: "开通群组", value: "「小明的家」")
            divider
            PaymentDetailRow(title: "支付通道", value: "微信钱包 (WeChat Pay)")
            divider
            HStack {
                Text("安全监管")
                    .font(.system(size: 14))
                    .foregroundStyle(.secondary)
                Spacer()
                HStack(spacing: 6) {
                    Image(systemName: "shield.checkered")
                        .foregroundStyle(Color(red: 0.2, green: 0.7, blue: 0.4))
                    Text("国家信创标准")
                        .font(.system(size: 14, weight: .medium))
                        .foregroundStyle(Color(red: 0.1, green: 0.12, blue: 0.2))
                }
            }
            .padding(.vertical, 12)
        }
        .padding(18)
        .background(
            RoundedRectangle(cornerRadius: 18, style: .continuous)
                .fill(.white)
                .shadow(color: .black.opacity(0.04), radius: 8, y: 3)
        )
    }

    private var payButton: some View {
        Button {
            path.append(ProfileRoute.result(plan))
        } label: {
            Text("输入支付密码 / 微信扫码一键扣款")
                .font(.system(size: 15, weight: .semibold))
                .foregroundStyle(.white)
                .multilineTextAlignment(.center)
                .frame(maxWidth: .infinity)
                .frame(height: 52)
                .background(
                    RoundedRectangle(cornerRadius: 14, style: .continuous)
                        .fill(wechatGreen)
                )
        }
    }

    private var disclaimer: some View {
        Text("当前为设计交互演示，点击按钮将模拟无感扣款并升级钻石 VIP。")
            .font(.system(size: 11))
            .foregroundStyle(.secondary)
            .multilineTextAlignment(.center)
            .padding(.horizontal, 8)
    }

    private var divider: some View {
        Divider().overlay(Color(red: 0.92, green: 0.93, blue: 0.95))
    }
}

private struct PaymentDetailRow: View {
    let title: String
    let value: String

    var body: some View {
        HStack {
            Text(title)
                .font(.system(size: 14))
                .foregroundStyle(.secondary)
            Spacer()
            Text(value)
                .font(.system(size: 14, weight: .medium))
                .foregroundStyle(Color(red: 0.1, green: 0.12, blue: 0.2))
        }
        .padding(.vertical, 12)
    }
}

#Preview {
    NavigationStack {
        MembershipPaymentView(path: .constant(NavigationPath()), plan: .monthly)
    }
}
