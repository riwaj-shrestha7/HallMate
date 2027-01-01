package com.example.hallmate.view

import android.content.Intent
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.hallmate.model.Hall
import com.example.hallmate.model.sampleHalls
import com.example.hallmate.repo.UserRepoImpl
import com.example.hallmate.viewmodel.UserViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun DashboardScreen(onHall: (Hall) -> Unit, onProfile: () -> Unit = {}, onBrowse: () -> Unit) {
    val context = LocalContext.current
    val userViewModel = remember { UserViewModel(UserRepoImpl()) }

    Page("Find your perfect venue") {
        Text("Book beautiful halls for your special moments.")
        Text("Logged in as ${FirebaseAuth.getInstance().currentUser?.email ?: ""}")
        Button(onClick = onBrowse) { Text("Browse all halls") }
        Text("Popular halls")
        HallCard(sampleHalls.first()) { onHall(sampleHalls.first()) }
        OutlinedButton(onClick = onProfile) { Text("My profile") }
        OutlinedButton(onClick = {
            userViewModel.logout()
            context.startActivity(Intent(context, LoginActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        }) { Text("Logout") }
    }
}