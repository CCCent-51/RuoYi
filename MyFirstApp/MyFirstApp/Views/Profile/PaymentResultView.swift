//
//  PaymentResultView.swift
//  MyFirstApp
//

import SwiftUI

struct PaymentResultView: View {
    @Binding var path: NavigationPath

    let plan: MembershipPlan

    private let primaryBlue = Color(red: 0.2, green: 0.45, blue: 0.95)

    var body: some View {
        ScrollView {
            VStack(spacing: 24) {
                successSection
                receiptCard
                inviteButton
                homeLink
            }
            .padding(.horizontal, 20)
            .padding(.top, 32)
            .padding(.bottom, 32)
        }
        .scrollBounceBehavior(.basedOnSize)
        .background(Color(red: 0.96, green: 0.97, blue: 0.99).ignoresSafeArea())
        .navigationTitle("支付结果")
        .navigationBarTitleDisplayMode(.inline)
        .navigationBarBackButtonHidden(true)
        .toolbar(.hidden, for: .tabBar)
        .toolbar {
            ToolbarItem(placement: .topBarTrailing) {
                Button("完成") {
                    path = NavigationPath()
                }
                .foregroundStyle(primaryBlue)
            }
        }
    }

    private var successSection: some View {
        VStack(spacing: 16) {
            ZStack {
                Circle()
                    .fill(Color(red: 0.92, green: 0.94, blue: 0.96))
                    .frame(width: 88, height: 88)

                Image(systemName: "checkmark")
                    .font(.system(size: 36, weight: .bold))
                    .foregroundStyle(.white)
                    .padding(20)
                    .background(Circle().fill(Color(red: 0.75, green: 0.78, blue: 0.82)))
            }

            Text("大家庭卡激活成功")
                .font(.system(size: 24, weight: .bold))
                .foregroundStyle(Color(red: 0.06, green: 0.08, blue: 0.14))

            Text("尊享 8 位家人最高看护共享席位")
                .font(.system(size: 14))
                .foregroundStyle(.secondary)
        }
    }

    private var receiptCard: some View {
        VStack(alignment: .leading, spacing: 16) {
            VStack(alignment: .leading, spacing: 8) {
                Text("RECEIPT 电子收据凭证")
                    .font(.system(size: 11, weight: .semibold))
                    .foregroundStyle(.secondary)
                    .tracking(0.5)

                Divider()
            }

            ReceiptRow(title: "交易单号", value: "TXN-2026-06-10-8911", mono: true)
            ReceiptRow(title: "实收金额", value: "\(plan.price) RMB", highlight: true)
            ReceiptRow(title: "开通时效", value: "永久有效 / 包月自动续费")
            ReceiptRow(title: "绑定家庭", value: "「小明的家」成员共享")
        }
        .padding(20)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(
            RoundedRectangle(cornerRadius: 18, style: .continuous)
                .fill(.white)
                .shadow(color: .black.opacity(0.05), radius: 10, y: 4)
        )
    }

    private var inviteButton: some View {
        Button {} label: {
            HStack(spacing: 8) {
                Image(systemName: "person.2.square.stack")
                Text("现在去邀请我的家人入伙")
            }
            .font(.system(size: 15, weight: .medium))
            .foregroundStyle(Color(red: 0.2, green: 0.22, blue: 0.28))
            .frame(maxWidth: .infinity)
            .frame(height: 50)
            .background(
                RoundedRectangle(cornerRadius: 14, style: .continuous)
                    .fill(Color(red: 0.94, green: 0.95, blue: 0.97))
            )
        }
    }

    private var homeLink: some View {
        Button {
            path = NavigationPath()
        } label: {
            Text("回到大本营首页摘要")
                .font(.system(size: 14, weight: .medium))
                .foregroundStyle(primaryBlue)
        }
    }
}

private struct ReceiptRow: View {
    let title: String
    let value: String
    var mono = false
    var highlight = false

    var body: some View {
        HStack(alignment: .top) {
            Text(title)
                .font(.system(size: 13))
                .foregroundStyle(.secondary)
                .frame(width: 72, alignment: .leading)

            Text(value)
                .font(.system(size: mono ? 13 : 14, weight: highlight ? .bold : .medium, design: mono ? .monospaced : .default))
                .foregroundStyle(highlight ? Color(red: 0.2, green: 0.65, blue: 0.4) : Color(red: 0.1, green: 0.12, blue: 0.2))
                .frame(maxWidth: .infinity, alignment: .leading)
        }
    }
}

#Preview {
    NavigationStack {
        PaymentResultView(path: .constant(NavigationPath()), plan: .monthly)
    }
}
