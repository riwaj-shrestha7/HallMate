package com.example.hallmate.repo

import com.example.hallmate.model.UserModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class UserRepoImpl : UserRepo {

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val ref by lazy { FirebaseDatabase.getInstance().getReference("users") }

    override fun login(email: String, password: String, callback: (Boolean, String) -> Unit) {
        if (email.isBlank() || password.isBlank()) return callback(false, "Please enter email and password")
        auth.signInWithEmailAndPassword(email.trim(), password).addOnCompleteListener {
            if (it.isSuccessful) callback(true, "Login successful")
            else callback(false, it.exception?.message ?: "Login failed")
        }
    }

    override fun register(email: String, password: String, callback: (Boolean, String, String?) -> Unit) {
        if (email.isBlank() || password.isBlank()) return callback(false, "Please fill all fields", null)
        if (password.length < 6) return callback(false, "Password needs at least 6 characters", null)
        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener {
            if (it.isSuccessful) callback(true, "Registration successful", auth.currentUser?.uid)
            else callback(false, it.exception?.message ?: "Registration failed", null)
        }
    }

    override fun forgotPassword(email: String, callback: (Boolean, String) -> Unit) {
        if (email.isBlank()) return callback(false, "Enter your email first")
        auth.sendPasswordResetEmail(email.trim()).addOnCompleteListener {
            if (it.isSuccessful) callback(true, "Check your email for the reset link")
            else callback(false, it.exception?.message ?: "Could not send email")
        }
    }

    override fun addUserToDatabase(
        userId: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(userId).setValue(model).addOnCompleteListener {
            if (it.isSuccessful) callback(true, "User saved successfully")
            else callback(false, it.exception?.message ?: "Could not save user")
        }
    }

    override fun logout() {
        auth.signOut()
    }
    override fun getUserById(userId: String, callback: (Boolean, String, UserModel?) -> Unit) {
        ref.child(userId).get().addOnCompleteListener {
            if (it.isSuccessful) callback(true, "Profile loaded", it.result.getValue(UserModel::class.java))
            else callback(false, it.exception?.message ?: "Could not load profile", null)
        }
    }

    override fun editProfile(userId: String, model: UserModel, callback: (Boolean, String) -> Unit) {
        val data = mapOf<String, Any>(
            "firstName" to model.firstName, "lName" to model.lName, "phone" to model.phone
        )
        ref.child(userId).updateChildren(data).addOnCompleteListener {
            if (it.isSuccessful) callback(true, "Profile updated")
            else callback(false, it.exception?.message ?: "Update failed")
        }
    }
}
