package com.example.hallmate.view

import android.widget.Toast
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.example.hallmate.model.UserModel
import com.example.hallmate.repo.UserRepoImpl
import com.example.hallmate.viewmodel.UserViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun ProfileScreen() {
    val context = LocalContext.current
    val viewModel = remember { UserViewModel(UserRepoImpl()) }
    val user = FirebaseAuth.getInstance().currentUser
    val uid = user?.uid ?: ""
    var first by remember { mutableStateOf("") }
    var last by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var loaded by remember { mutableStateOf(false) }
    fun toast(text: String) = Toast.makeText(context, text, Toast.LENGTH_SHORT).show()

    LaunchedEffect(uid) {
        viewModel.getUserById(uid) { ok, message, model ->
            if (ok) {
                first = model?.firstName ?: ""
                last = model?.lName ?: ""
                phone = model?.phone ?: ""
                loaded = true
            } else toast(message)
        }
    }

    Page("My profile") {
        Text(user?.email ?: "")
        OutlinedTextField(first, { first = it }, label = { Text("First name") })
        OutlinedTextField(last, { last = it }, label = { Text("Last name") })
        OutlinedTextField(phone, { phone = it }, label = { Text("Phone") })
        Button(enabled = loaded, onClick = {
            val model = UserModel(uid, user?.email ?: "", first.trim(), last.trim(), phone.trim())
            viewModel.editProfile(uid, model) { _, message -> toast(message) }
        }) { Text("Save changes") }
    }
}