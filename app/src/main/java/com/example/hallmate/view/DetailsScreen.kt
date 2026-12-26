package com.example.hallmate.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.hallmate.model.Hall

@Composable
fun DetailsScreen(hall: Hall, onBack: (() -> Unit)? = null, onBook: () -> Unit) {
    Page("Hall details") {
        if (onBack != null) {
            TextButton(onClick = onBack) { Text("← Back") }
        }
        Photo()
        Text(hall.name, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("${hall.city}, Nepal • Up to ${hall.guests} guests")
        Text("${hall.price} starting price / event", color = Orange)
        Text("Amenities: Parking available • Catering available")
        Text("A spacious venue for weddings, receptions and family celebrations.")
        // Button is below the text, so it cannot cover it
        Text("Availability is confirmed by the hall coordinator.")
        Button(onClick = onBook, modifier = Modifier.fillMaxWidth()) { Text("Book this hall") }
    }
}
