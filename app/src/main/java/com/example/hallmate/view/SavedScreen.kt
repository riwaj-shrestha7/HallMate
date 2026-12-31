package com.example.hallmate.view

import android.content.Context
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.example.hallmate.model.Hall
import com.example.hallmate.model.sampleHalls

@Composable
fun SavedScreen(onHall: (Hall) -> Unit) {
    val prefs = LocalContext.current.getSharedPreferences("saved", Context.MODE_PRIVATE)
    val names = prefs.getStringSet("halls", emptySet()) ?: emptySet()
    val halls = sampleHalls.filter { it.name in names }
    Page("Saved halls") {
        if (halls.isEmpty()) Text("You have not saved any halls.")
        halls.forEach { hall -> HallCard(hall) { onHall(hall) } }
    }
}