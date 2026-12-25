package com.example.hallmate.view

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.hallmate.model.Booking

@Composable
fun MyBookingsScreen(bookings: List<Booking>, onCancel: ((Booking) -> Unit)? = null) {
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
        filteredBookings.forEach { booking ->
            val statusColor = when (booking.status) {
                "Approved" -> Color(0xFF2E7D32)
                "Rejected" -> Color(0xFFC62828)
                else -> Orange
            }
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(booking.hall)
                    Text("${booking.event} • ${booking.date}")
                    Text(booking.status, color = statusColor)
                    Text("Booking ID: ${booking.id}")
                    if (booking.status == "Pending") {
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick = { onCancel?.invoke(booking) }) {
                            Text("Cancel booking")
                        }
                    }
                }
            }
        }
    }
}
