package com.example.hallmate.view

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.hallmate.model.Booking

@Composable
fun MyBookingsScreen(bookings: List<Booking>) {
    var filter by rememberSaveable { mutableStateOf("All") }
    val filteredBookings = bookings.filter { filter == "All" || it.status == filter }
    Page("My bookings") {
        Row(Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "Pending", "Approved", "Rejected").forEach {
                FilterChip(filter == it, { filter = it }, { Text(it) })
            }
        }
        Text("${filteredBookings.size} bookings")
        if (filteredBookings.isEmpty()) Text("No bookings here yet.")
        filteredBookings.forEach {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(it.hall)
                    Text("${it.event} • ${it.date}")
                    Text(it.status, color = Orange)
                    Text("Booking ID: ${it.id}")
                }
            }
        }
    }
}
