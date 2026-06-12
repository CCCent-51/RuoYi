//
//  DiscoverView.swift
//  MyFirstApp
//

import SwiftUI

struct DiscoverView: View {
    private let items = [
        ("star.fill", "推荐", "为你精选的内容"),
        ("flame.fill", "热门", "当前最受欢迎的话题"),
        ("map.fill", "附近", "发现身边的新鲜事")
    ]

    var body: some View {
        NavigationStack {
            List {
                Section("探索") {
                    ForEach(items, id: \.1) { icon, title, subtitle in
                        HStack(spacing: 14) {
                            Image(systemName: icon)
                                .font(.title2)
                                .foregroundStyle(.tint)
                                .frame(width: 36)

                            VStack(alignment: .leading, spacing: 4) {
                                Text(title)
                                    .font(.headline)
                                Text(subtitle)
                                    .font(.subheadline)
                                    .foregroundStyle(.secondary)
                            }
                        }
                        .padding(.vertical, 4)
                    }
                }

                Section("说明") {
                    Text("这是示例页面，你可以在这里放置分类、活动、搜索等功能。")
                        .font(.subheadline)
                        .foregroundStyle(.secondary)
                }
            }
            .navigationTitle("发现")
        }
    }
}

#Preview {
    DiscoverView()
}
