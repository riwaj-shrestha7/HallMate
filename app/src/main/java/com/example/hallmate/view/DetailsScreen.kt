package com.example.hallmate.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.hallmate.model.Hall

@Composable
fun DetailsScreen(hall: Hall, onBook: () -> Unit) {
    Page("Hall details") {
        Photo()
        Text(hall.name)
        Text("${hall.city}, Nepal • Up to ${hall.guests} guests")
        Text("${hall.price} starting price / event", color = Orange)
        Text("A spacious venue for weddings, receptions and family celebrations.")
        // Button is below the text, so it cannot cover it
        Text("Availability is confirmed by the hall coordinator.")
        Button(onClick = onBook, modifier = Modifier.fillMaxWidth()) { Text("Book this hall") }
    }
}
