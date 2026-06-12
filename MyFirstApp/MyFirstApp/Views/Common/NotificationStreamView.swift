//
//  NotificationStreamView.swift
//  MyFirstApp
//

import SwiftUI

struct NotificationStreamView: View {
    @State private var notifications = AppNotification.mockList

    private let primaryBlue = Color(red: 0.2, green: 0.45, blue: 0.95)
    private let pageBackground = Color(red: 0.96, green: 0.97, blue: 0.99)

    private var hasUnread: Bool {
        notifications.contains { !$0.isRead }
    }

    var body: some View {
        ScrollView {
            LazyVStack(spacing: 12) {
                ForEach($notifications) { $notification in
                    NotificationCard(
                        notification: $notification,
                        primaryBlue: primaryBlue
                    )
                }
            }
            .padding(.horizontal, 16)
            .padding(.top, 12)
            .padding(.bottom, 28)
        }
        .scrollBounceBehavior(.basedOnSize)
        .background(pageBackground.ignoresSafeArea())
        .navigationTitle("微提醒消息流")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar(.hidden, for: .tabBar)
        .toolbar {
            ToolbarItem(placement: .topBarTrailing) {
                Button("一键已读") {
                    markAllRead()
                }
                .font(.system(size: 14, weight: .medium))
                .foregroundStyle(hasUnread ? primaryBlue : .secondary)
                .disabled(!hasUnread)
            }
        }
    }

    private func markAllRead() {
        for index in notifications.indices {
            notifications[index].isRead = true
        }
    }
}

// MARK: - Notification Card

private struct NotificationCard: View {
    @Binding var notification: AppNotification
    let primaryBlue: Color

    var body: some View {
        HStack(alignment: .top, spacing: 0) {
            Rectangle()
                .fill(notification.isRead ? Color.gray.opacity(0.25) : primaryBlue)
                .frame(width: 3)
                .padding(.vertical, 4)

            VStack(alignment: .leading, spacing: 10) {
                HStack(alignment: .top) {
                    Text(notification.title)
                        .font(.system(size: 15, weight: .semibold))
                        .foregroundStyle(Color(red: 0.08, green: 0.1, blue: 0.18))
                        .lineLimit(2)

                    Spacer(minLength: 8)

                    Text(notification.time)
                        .font(.system(size: 12))
                        .foregroundStyle(.secondary)
                }

                Text(notification.body)
                    .font(.system(size: 13))
                    .foregroundStyle(Color(red: 0.4, green: 0.43, blue: 0.48))
                    .lineSpacing(4)
                    .fixedSize(horizontal: false, vertical: true)

                HStack {
                    Text(notification.date)
                        .font(.system(size: 12))
                        .foregroundStyle(.secondary)

                    Spacer()

                    if !notification.isRead {
                        Button("设为已读") {
                            notification.isRead = true
                        }
                        .font(.system(size: 12, weight: .medium))
                        .foregroundStyle(primaryBlue)
                    }
                }
            }
            .padding(.leading, 14)
            .padding(.trailing, 16)
            .padding(.vertical, 16)
        }
        .background(
            RoundedRectangle(cornerRadius: 14, style: .continuous)
                .fill(.white)
                .shadow(color: .black.opacity(0.04), radius: 6, y: 2)
        )
        .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
    }
}

#Preview {
    NavigationStack {
        NotificationStreamView()
    }
}
