package com.example.hallmate.repo

import com.example.hallmate.model.UserModel

interface UserRepo {
    fun login(
        email: String, password: String,
        callback: (Boolean, String) -> Unit
    )
    fun forgotPassword(email: String, callback: (Boolean, String) -> Unit)
    fun register(
        email: String, password: String,
        callback: (Boolean, String, String?) -> Unit
    )

    fun getUserById(userId: String, callback: (Boolean, String, UserModel?) -> Unit)
    fun editProfile(userId: String, model: UserModel, callback: (Boolean, String) -> Unit)

    fun addUserToDatabase(
        userId: String, model: UserModel,
        callback: (Boolean, String) -> Unit
    )
    fun logout()
}
