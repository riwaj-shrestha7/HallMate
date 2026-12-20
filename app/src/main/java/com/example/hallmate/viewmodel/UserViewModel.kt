package com.example.hallmate.viewmodel

import com.example.hallmate.repo.UserRepo

class UserViewModel(val repo: UserRepo) {

    fun login(
        email: String, password: String,
        callback: (Boolean, String) -> Unit
    ) {
        repo.login(email, password, callback)
    }
}