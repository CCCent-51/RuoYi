//
//  LoginView.swift
//  MyFirstApp
//

import SwiftUI

struct LoginView: View {
    @Environment(UserManager.self) private var userManager

    @State private var hasAgreed = true
    @State private var showAgreementAlert = false
    @State private var activeSheet: LegalSheet?

    private enum LegalSheet: Identifiable {
        case userAgreement
        case privacyPolicy

        var id: Self { self }

        var title: String {
            switch self {
            case .userAgreement: return "用户协议"
            case .privacyPolicy: return "隐私政策"
            }
        }
    }

    var body: some View {
        ZStack {
            backgroundGradient

            VStack(spacing: 0) {
                Spacer()

                brandingSection
                    .padding(.bottom, 48)

                Spacer()

                actionSection
                    .padding(.horizontal, 28)
                    .padding(.bottom, 40)
            }
        }
        .alert("请先同意协议", isPresented: $showAgreementAlert) {
            Button("知道了", role: .cancel) {}
        } message: {
            Text("请阅读并同意《用户协议》、《隐私政策》后再登录。")
        }
        .sheet(item: $activeSheet) { sheet in
            LegalDocumentSheet(title: sheet.title)
        }
    }

    // MARK: - Background

    private var backgroundGradient: some View {
        LinearGradient(
            colors: [
                Color(red: 0.82, green: 0.91, blue: 0.98),
                Color(red: 0.93, green: 0.96, blue: 1.0),
                .white
            ],
            startPoint: .top,
            endPoint: .bottom
        )
        .ignoresSafeArea()
    }

    // MARK: - Branding

    private var brandingSection: some View {
        VStack(spacing: 20) {
            appIcon

            Text("别过期啦")
                .font(.system(size: 32, weight: .bold))
                .foregroundStyle(Color(red: 0.1, green: 0.15, blue: 0.25))

            Text("记一记，到期提醒你")
                .font(.system(size: 18, weight: .medium))
                .foregroundStyle(Color(red: 0.2, green: 0.45, blue: 0.85))

            Text("为您和家人的每件食品、药品、彩妆，\n提供最暖心的安全保质期预警。")
                .font(.system(size: 14))
                .foregroundStyle(Color(red: 0.45, green: 0.5, blue: 0.58))
                .multilineTextAlignment(.center)
                .lineSpacing(4)
                .padding(.horizontal, 36)
        }
    }

    private var appIcon: some View {
        ZStack {
            RoundedRectangle(cornerRadius: 28, style: .continuous)
                .fill(
                    LinearGradient(
                        colors: [
                            Color(red: 0.35, green: 0.65, blue: 0.95),
                            Color(red: 0.55, green: 0.45, blue: 0.95)
                        ],
                        startPoint: .topLeading,
                        endPoint: .bottomTrailing
                    )
                )
                .frame(width: 108, height: 108)
                .shadow(color: Color(red: 0.35, green: 0.55, blue: 0.9).opacity(0.35), radius: 16, y: 8)

            Text("🥛")
                .font(.system(size: 52))
        }
    }

    // MARK: - Actions

    private var actionSection: some View {
        VStack(spacing: 20) {
            Button(action: handleWeChatLogin) {
                Text("微信一键安全授权登录")
                    .font(.system(size: 17, weight: .semibold))
                    .foregroundStyle(.white)
                    .frame(maxWidth: .infinity)
                    .frame(height: 52)
                    .background(
                        RoundedRectangle(cornerRadius: 26, style: .continuous)
                            .fill(Color(red: 0.13, green: 0.75, blue: 0.38))
                    )
            }

            agreementBox
        }
    }

    private var agreementBox: some View {
        HStack(alignment: .top, spacing: 10) {
            Button {
                hasAgreed.toggle()
            } label: {
                Image(systemName: hasAgreed ? "checkmark.circle.fill" : "circle")
                    .font(.system(size: 20))
                    .foregroundStyle(hasAgreed ? Color(red: 0.2, green: 0.45, blue: 0.85) : .gray.opacity(0.4))
            }
            .buttonStyle(.plain)

            agreementText
                .frame(maxWidth: .infinity, alignment: .leading)
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 14)
        .background(
            RoundedRectangle(cornerRadius: 14, style: .continuous)
                .fill(.white)
                .overlay(
                    RoundedRectangle(cornerRadius: 14, style: .continuous)
                        .stroke(Color.gray.opacity(0.18), lineWidth: 1)
                )
        )
    }

    private var agreementText: some View {
        Text(agreementAttributedString)
            .font(.system(size: 13))
            .foregroundStyle(Color(red: 0.45, green: 0.5, blue: 0.58))
            .environment(\.openURL, OpenURLAction { url in
                switch url.absoluteString {
                case "agreement://user":
                    activeSheet = .userAgreement
                case "agreement://privacy":
                    activeSheet = .privacyPolicy
                default:
                    break
                }
                return .handled
            })
    }

    private var agreementAttributedString: AttributedString {
        var text = AttributedString("我已阅读并同意")
        var userAgreement = AttributedString("《用户协议》")
        userAgreement.foregroundColor = Color(red: 0.2, green: 0.45, blue: 0.85)
        userAgreement.link = URL(string: "agreement://user")

        let comma1 = AttributedString("、")
        var privacy = AttributedString("《隐私政策》")
        privacy.foregroundColor = Color(red: 0.2, green: 0.45, blue: 0.85)
        privacy.link = URL(string: "agreement://privacy")

        let tail = AttributedString("以及相关的共享条款。")

        text.append(userAgreement)
        text.append(comma1)
        text.append(privacy)
        text.append(tail)
        return text
    }

    // MARK: - Login Action

    private func handleWeChatLogin() {
        guard hasAgreed else {
            showAgreementAlert = true
            return
        }
        // TODO: 接入微信授权登录 API
        userManager.mockWeChatLogin()
    }
}

// MARK: - Legal Sheet

private struct LegalDocumentSheet: View {
    let title: String
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        NavigationStack {
            ScrollView {
                Text("此处为\(title)占位内容，接入后端后可替换为正式文档。")
                    .font(.body)
                    .foregroundStyle(.secondary)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding()
            }
            .navigationTitle(title)
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    Button("关闭") { dismiss() }
                }
            }
        }
    }
}

#Preview {
    LoginView()
        .appPreviewEnvironments()
}
