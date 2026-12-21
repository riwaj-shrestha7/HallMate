package com.example.hallmate.repo

import com.example.hallmate.model.UserModel
import java.util.UUID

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

    override fun register(
        email: String,
        password: String,
        callback: (Boolean, String, String?) -> Unit
    ) {
        if (email.isBlank() || password.isBlank()) {
            callback(false, "Please fill all fields", null)
        } else {
            val userId = UUID.randomUUID().toString()
            callback(true, "Registration successful", userId)
        }
    }

    override fun addUserToDatabase(
        userId: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        callback(true, "User saved successfully")
    }
}
