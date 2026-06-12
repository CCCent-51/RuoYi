//
//  ProfileViewModel.swift
//  MyFirstApp
//

import Foundation

@Observable
final class ProfileViewModel {
    var username = ""
    var password = ""
    var isLoading = false
    var errorMessage: String?

    func login(userManager: UserManager) async {
        isLoading = true
        errorMessage = nil

        do {
            try await userManager.login(username: username, password: password)
            password = ""
        } catch {
            errorMessage = error.localizedDescription
        }

        isLoading = false
    }

    func logout(userManager: UserManager) {
        userManager.logout()
        username = ""
        password = ""
        errorMessage = nil
    }
}
