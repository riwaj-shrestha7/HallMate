package com.example.hallmate.view

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import com.example.hallmate.model.Hall
import com.example.hallmate.model.sampleHalls

@Composable
fun DashboardScreen(onHall: (Hall) -> Unit, onBrowse: () -> Unit) {
    Page("Find your perfect venue") {
        Text("Book beautiful halls for your special moments.")
        Button(onClick = onBrowse) { Text("Browse all halls") }
        Text("Popular halls")
        HallCard(sampleHalls.first()) { onHall(sampleHalls.first()) }
    }
}
