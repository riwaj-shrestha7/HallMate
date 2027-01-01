package com.example.hallmate.viewmodel

import androidx.lifecycle.ViewModel
import com.example.hallmate.model.UserModel
import com.example.hallmate.repo.UserRepo

class UserViewModel(val repo: UserRepo) : ViewModel() {

    fun login(
        email: String, password: String,
        callback: (Boolean, String) -> Unit
    ) {
        repo.login(email, password, callback)
    }

    fun register(
        email: String, password: String,
        callback: (Boolean, String, String?) -> Unit
    ) {
        repo.register(email, password, callback)
    }

    fun forgotPassword(email: String, callback: (Boolean, String) -> Unit) {
        repo.forgotPassword(email, callback)
    }

    fun addUserToDatabase(
        userId: String, model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        repo.addUserToDatabase(userId, model, callback)
    }

    fun logout() {
        repo.logout()
    }
    fun getUserById(userId: String, callback: (Boolean, String, UserModel?) -> Unit) =
        repo.getUserById(userId, callback)

    fun editProfile(userId: String, model: UserModel, callback: (Boolean, String) -> Unit) =
        repo.editProfile(userId, model, callback)
}
