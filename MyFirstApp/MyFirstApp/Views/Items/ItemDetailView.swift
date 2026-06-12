//
//  ItemDetailView.swift
//  MyFirstApp
//

import SwiftUI

struct ItemDetailView: View {
    @Environment(\.dismiss) private var dismiss
    @Environment(ItemStore.self) private var itemStore

    let item: ExpiryItem

    private let primaryBlue = Color(red: 0.2, green: 0.45, blue: 0.95)

    var body: some View {
        ScrollView {
            VStack(spacing: 16) {
                countdownCard
                propertySection
                butlerNoteCard
                registeredByCard
                actionButtons
            }
            .padding(.horizontal, 16)
            .padding(.bottom, 32)
        }
        .scrollBounceBehavior(.basedOnSize)
        .background(Color(red: 0.95, green: 0.96, blue: 0.98).ignoresSafeArea())
        .navigationBarBackButtonHidden(true)
        .toolbar(.hidden, for: .tabBar)
        .toolbar {
            ToolbarItem(placement: .topBarLeading) {
                Button {
                    dismiss()
                } label: {
                    HStack(spacing: 4) {
                        Image(systemName: "chevron.left")
                        Text("返回")
                    }
                    .font(.system(size: 16))
                    .foregroundStyle(primaryBlue)
                }
            }

            ToolbarItem(placement: .principal) {
                Text("物品档案卡")
                    .font(.system(size: 17, weight: .semibold))
            }

            ToolbarItem(placement: .topBarTrailing) {
                Button("分享") {}
                    .font(.system(size: 16))
                    .foregroundStyle(primaryBlue)
            }
        }
    }

    // MARK: - Countdown Card

    private var countdownCard: some View {
        VStack(alignment: .leading, spacing: 14) {
            Text("COUNTDOWN")
                .font(.system(size: 11, weight: .semibold))
                .foregroundStyle(.white.opacity(0.85))
                .tracking(0.8)

            countdownTitleText

            Rectangle()
                .fill(.white.opacity(0.25))
                .frame(height: 1)

            Text(item.name)
                .font(.system(size: 18, weight: .bold))
                .foregroundStyle(.white)

            Text(item.detailCountdownSubtitle)
                .font(.system(size: 13))
                .foregroundStyle(.white.opacity(0.82))
        }
        .padding(20)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(
            RoundedRectangle(cornerRadius: 20, style: .continuous)
                .fill(
                    LinearGradient(
                        colors: item.countdownGradient,
                        startPoint: .topLeading,
                        endPoint: .bottomTrailing
                    )
                )
                .shadow(color: item.countdownGradient[0].opacity(0.35), radius: 12, y: 6)
        )
    }

    private var countdownTitleText: some View {
        Group {
            if item.daysRemaining < 0 {
                let days = abs(item.daysRemaining)
                (
                    Text("\(days)")
                        .font(.system(size: 44, weight: .bold)) +
                    Text(" 天前过期")
                        .font(.system(size: 22, weight: .bold))
                )
            } else if item.daysRemaining == 0 {
                Text("今天到期")
                    .font(.system(size: 36, weight: .bold))
            } else {
                (
                    Text("还剩 ")
                        .font(.system(size: 22, weight: .bold)) +
                    Text("\(item.daysRemaining)")
                        .font(.system(size: 44, weight: .bold)) +
                    Text(" 天")
                        .font(.system(size: 22, weight: .bold))
                )
            }
        }
        .foregroundStyle(.white)
    }

    // MARK: - Properties

    private var propertySection: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("属性摘要")
                .font(.system(size: 13))
                .foregroundStyle(.secondary)
                .padding(.leading, 4)

            LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 10) {
                PropertyCard(
                    icon: "mappin.circle.fill",
                    iconColor: primaryBlue,
                    title: "存放位置",
                    value: item.location
                )
                PropertyCard(
                    icon: "clock.fill",
                    iconColor: Color(red: 0.95, green: 0.55, blue: 0.2),
                    title: "数量规格",
                    value: item.quantity
                )
                PropertyCard(
                    icon: "calendar",
                    iconColor: Color(red: 0.2, green: 0.65, blue: 0.4),
                    title: "有效期至",
                    value: item.formattedExpiryDate
                )
                PropertyCard(
                    icon: "barcode",
                    iconColor: Color(red: 0.55, green: 0.4, blue: 0.9),
                    title: "条形码",
                    value: item.displayBarcode
                )
            }
        }
    }

    // MARK: - Butler Note

    private var butlerNoteCard: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack(spacing: 8) {
                Image(systemName: "doc.text.fill")
                    .foregroundStyle(Color(red: 0.55, green: 0.4, blue: 0.9))
                Text("管家备注")
                    .font(.system(size: 14, weight: .medium))
                    .foregroundStyle(.secondary)
            }

            Text(item.detailButlerNote)
                .font(.system(size: 15))
                .foregroundStyle(Color(red: 0.15, green: 0.18, blue: 0.28))
                .lineSpacing(4)
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .fill(.white)
                .shadow(color: .black.opacity(0.04), radius: 6, y: 2)
        )
    }

    // MARK: - Registered By

    private var registeredByCard: some View {
        HStack {
            VStack(alignment: .leading, spacing: 6) {
                Text("REGISTERED BY")
                    .font(.system(size: 10, weight: .semibold))
                    .foregroundStyle(primaryBlue)
                    .tracking(0.6)

                Text("物品录入人：\(item.registeredBy)")
                    .font(.system(size: 15, weight: .medium))
                    .foregroundStyle(Color(red: 0.1, green: 0.12, blue: 0.2))
            }

            Spacer()

            Text(String(item.registeredBy.prefix(1)))
                .font(.system(size: 15, weight: .bold))
                .foregroundStyle(.white)
                .frame(width: 36, height: 36)
                .background(Circle().fill(primaryBlue))
        }
        .padding(16)
        .background(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .fill(Color(red: 0.92, green: 0.96, blue: 1.0))
        )
    }

    // MARK: - Actions

    private var actionButtons: some View {
        HStack(spacing: 12) {
            Button {
                itemStore.remove(id: item.id)
                dismiss()
            } label: {
                HStack(spacing: 8) {
                    Image(systemName: "checkmark.circle.fill")
                    Text("我已享用完")
                }
                .font(.system(size: 15, weight: .semibold))
                .foregroundStyle(.white)
                .frame(maxWidth: .infinity)
                .frame(height: 50)
                .background(
                    RoundedRectangle(cornerRadius: 14, style: .continuous)
                        .fill(Color(red: 0.2, green: 0.75, blue: 0.42))
                )
            }

            Button {
                itemStore.remove(id: item.id)
                dismiss()
            } label: {
                HStack(spacing: 8) {
                    Image(systemName: "trash.fill")
                    Text("坏掉扔掉啦")
                }
                .font(.system(size: 15, weight: .semibold))
                .foregroundStyle(Color(red: 0.9, green: 0.3, blue: 0.3))
                .frame(maxWidth: .infinity)
                .frame(height: 50)
                .background(
                    RoundedRectangle(cornerRadius: 14, style: .continuous)
                        .stroke(Color(red: 0.9, green: 0.3, blue: 0.3), lineWidth: 1.5)
                        .background(
                            RoundedRectangle(cornerRadius: 14, style: .continuous)
                                .fill(.white)
                        )
                )
            }
        }
    }
}

// MARK: - Property Card

private struct PropertyCard: View {
    let icon: String
    let iconColor: Color
    let title: String
    let value: String

    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            Image(systemName: icon)
                .font(.system(size: 18))
                .foregroundStyle(iconColor)

            Text(title)
                .font(.system(size: 12))
                .foregroundStyle(.secondary)

            Text(value)
                .font(.system(size: 16, weight: .bold))
                .foregroundStyle(Color(red: 0.1, green: 0.12, blue: 0.2))
                .lineLimit(2)
                .minimumScaleFactor(0.8)
        }
        .padding(14)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(
            RoundedRectangle(cornerRadius: 14, style: .continuous)
                .fill(.white)
                .shadow(color: .black.opacity(0.04), radius: 4, y: 2)
        )
    }
}

#Preview {
    NavigationStack {
        ItemDetailView(
            item: ExpiryItem(
                id: 3,
                name: "迪奥唇膏 #999",
                emoji: "💄",
                category: .cosmetics,
                expiryDate: Calendar.current.date(byAdding: .day, value: -2, to: Date())!,
                quantity: "1支",
                location: "卧室",
                barcode: "3348901231821",
                alertDays: 3,
                registeredBy: "小明",
                note: "已过期 2 天，不建议再度上唇涂抹，可留作展示纪念。"
            )
        )
    }
    .environment(ItemStore.shared)
}
