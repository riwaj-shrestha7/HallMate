package com.example.hallmate.repo

class UserRepoImpl : UserRepo {

    override fun login(
        email: String,
        password: String,
        callback: (Boolean, String) -> Unit
    ) {
        if (email.isBlank() || password.isBlank()) {
            callback(false, "Please enter email and password")
        } else {
            callback(true, "Login successful")
        }
    }
}


