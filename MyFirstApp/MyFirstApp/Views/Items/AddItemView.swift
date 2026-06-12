//
//  AddItemView.swift
//  MyFirstApp
//

import SwiftUI

struct AddItemView: View {
    @Environment(\.dismiss) private var dismiss
    @Environment(ItemStore.self) private var itemStore

    let prefill: AddItemPrefill?

    @State private var viewModel: AddItemViewModel
    @State private var showDatePicker = false

    private let primaryBlue = Color(red: 0.2, green: 0.45, blue: 0.95)

    init(prefill: AddItemPrefill? = nil, itemStore: ItemStore = .shared) {
        self.prefill = prefill
        _viewModel = State(initialValue: AddItemViewModel(itemStore: itemStore, prefill: prefill))
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 16) {
                    basicInfoCard
                    expiryCard
                    photoCard
                    saveButton
                }
                .padding(16)
                .padding(.bottom, 24)
            }
            .background(Color(red: 0.95, green: 0.96, blue: 0.98).ignoresSafeArea())
            .navigationTitle("登记守护档案")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .topBarLeading) {
                    Button("取消") { dismiss() }
                        .foregroundStyle(primaryBlue)
                }
                ToolbarItem(placement: .topBarTrailing) {
                    Button("保存") { saveAndDismiss() }
                        .foregroundStyle(primaryBlue)
                        .fontWeight(.semibold)
                        .disabled(!viewModel.canSave)
                }
            }
            .sheet(isPresented: $showDatePicker) {
                DatePickerSheet(date: $viewModel.expiryDate)
            }
        }
    }

    // MARK: - Card 1: Basic Info

    private var basicInfoCard: some View {
        VStack(spacing: 0) {
            VStack(alignment: .leading, spacing: 10) {
                Text("物品名称")
                    .font(.system(size: 14))
                    .foregroundStyle(.secondary)

                TextField("请输入物品名称", text: $viewModel.name)
                    .font(.system(size: 17, weight: .semibold))
                    .foregroundStyle(Color(red: 0.1, green: 0.12, blue: 0.2))
            }
            .padding(.horizontal, 16)
            .padding(.vertical, 14)

            if let barcode = viewModel.barcode {
                HStack {
                    Text("条码")
                        .font(.system(size: 13))
                        .foregroundStyle(.secondary)
                    Spacer()
                    Text(barcode)
                        .font(.system(size: 13, weight: .medium))
                        .foregroundStyle(primaryBlue)
                }
                .padding(.horizontal, 16)
                .padding(.bottom, 12)
            }

            divider

            VStack(alignment: .leading, spacing: 12) {
                Text("分类")
                    .font(.system(size: 14))
                    .foregroundStyle(.secondary)

                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 8) {
                        ForEach(ExpiryCategory.allCases) { cat in
                            Button {
                                viewModel.category = cat
                            } label: {
                                Text(cat.rawValue)
                                    .font(.system(size: 13, weight: .medium))
                                    .foregroundStyle(viewModel.category == cat ? .white : .secondary)
                                    .padding(.horizontal, 14)
                                    .padding(.vertical, 8)
                                    .background(
                                        Capsule()
                                            .fill(viewModel.category == cat ? primaryBlue : Color(red: 0.93, green: 0.94, blue: 0.96))
                                    )
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }
            }
            .padding(.horizontal, 16)
            .padding(.vertical, 14)

            divider

            formRow(title: "登记数量") {
                HStack(spacing: 16) {
                    Spacer()
                    Button {
                        if viewModel.quantity > 1 { viewModel.quantity -= 1 }
                    } label: {
                        Image(systemName: "minus")
                            .frame(width: 32, height: 32)
                            .background(Circle().fill(Color(red: 0.93, green: 0.94, blue: 0.96)))
                    }

                    Text("\(viewModel.quantity)")
                        .font(.system(size: 18, weight: .semibold))
                        .frame(minWidth: 24)

                    Button {
                        viewModel.quantity += 1
                    } label: {
                        Image(systemName: "plus")
                            .frame(width: 32, height: 32)
                            .background(Circle().fill(Color(red: 0.93, green: 0.94, blue: 0.96)))
                    }
                }
            }
        }
        .background(cardBackground)
    }

    // MARK: - Card 2: Expiry

    private var expiryCard: some View {
        VStack(spacing: 0) {
            Button { showDatePicker = true } label: {
                HStack {
                    VStack(alignment: .leading, spacing: 6) {
                        Text("到期日期（*必填）")
                            .font(.system(size: 14))
                            .foregroundStyle(Color(red: 0.9, green: 0.3, blue: 0.3))

                        Text(viewModel.expiryDateText)
                            .font(.system(size: 28, weight: .bold))
                            .foregroundStyle(Color(red: 0.9, green: 0.3, blue: 0.3))
                    }

                    Spacer()

                    Image(systemName: "calendar")
                        .font(.title3)
                        .foregroundStyle(.secondary)
                }
                .padding(.horizontal, 16)
                .padding(.vertical, 14)
            }
            .buttonStyle(.plain)

            divider

            HStack {
                Text("存放位置（*必填）")
                    .font(.system(size: 14))
                    .foregroundStyle(.secondary)

                Spacer()

                Picker("", selection: $viewModel.location) {
                    ForEach(AddItemViewModel.locations, id: \.self) { loc in
                        Text(loc).tag(loc)
                    }
                }
                .pickerStyle(.menu)
                .tint(Color(red: 0.1, green: 0.12, blue: 0.2))
            }
            .padding(.horizontal, 16)
            .padding(.vertical, 14)

            divider

            VStack(alignment: .leading, spacing: 12) {
                HStack {
                    VStack(alignment: .leading, spacing: 4) {
                        Text("智能警戒倒计时提醒")
                            .font(.system(size: 15, weight: .medium))

                        Text("提前多少天向全员系统下发特急警告")
                            .font(.system(size: 12))
                            .foregroundStyle(.secondary)
                    }

                    Spacer()

                    Text("\(Int(viewModel.alertDays))")
                        .font(.system(size: 16, weight: .bold))
                        .foregroundStyle(primaryBlue)
                        .frame(width: 36, height: 36)
                        .background(
                            RoundedRectangle(cornerRadius: 8, style: .continuous)
                                .fill(primaryBlue.opacity(0.1))
                        )
                }

                Slider(value: $viewModel.alertDays, in: 1...30, step: 1)
                    .tint(primaryBlue)
            }
            .padding(.horizontal, 16)
            .padding(.vertical, 14)
        }
        .background(cardBackground)
    }

    // MARK: - Card 3: Photo

    private var photoCard: some View {
        VStack(spacing: 10) {
            Image(systemName: "camera")
                .font(.system(size: 32))
                .foregroundStyle(primaryBlue.opacity(0.6))

            Button {} label: {
                Text("拍摄包装，并绑定配制图")
                    .font(.system(size: 14, weight: .medium))
                    .foregroundStyle(primaryBlue)
            }

            Text("开启智能识字，可免除手动输入")
                .font(.system(size: 12))
                .foregroundStyle(.secondary)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 28)
        .background(cardBackground)
    }

    // MARK: - Save Button

    private var saveButton: some View {
        Button(action: saveAndDismiss) {
            Text("保存开启到期守护")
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
        .disabled(!viewModel.canSave)
        .opacity(viewModel.canSave ? 1 : 0.5)
    }

    private var cardBackground: some View {
        RoundedRectangle(cornerRadius: 18, style: .continuous)
            .fill(.white)
            .shadow(color: .black.opacity(0.04), radius: 6, y: 2)
    }

    private var divider: some View {
        Divider().padding(.horizontal, 16)
    }

    private func formRow(title: String, @ViewBuilder content: () -> some View) -> some View {
        HStack {
            Text(title)
                .font(.system(size: 14))
                .foregroundStyle(.secondary)

            Spacer()

            content()
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 14)
    }

    private func saveAndDismiss() {
        viewModel.save()
        itemStore.pendingAddPrefill = nil
        dismiss()
    }
}

// MARK: - Date Picker Sheet

private struct DatePickerSheet: View {
    @Binding var date: Date
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        NavigationStack {
            DatePicker(
                "到期日期",
                selection: $date,
                displayedComponents: .date
            )
            .datePickerStyle(.graphical)
            .padding()
            .navigationTitle("选择到期日期")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    Button("完成") { dismiss() }
                }
            }
        }
        .presentationDetents([.medium])
    }
}

#Preview {
    AddItemView()
        .environment(ItemStore.shared)
}
