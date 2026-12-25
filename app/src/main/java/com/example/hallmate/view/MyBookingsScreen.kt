package com.example.hallmate.view

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.hallmate.model.Booking

@Composable
fun MyBookingsScreen(
    bookings: List<Booking>,
    confirmationMessage: String? = null,
    onDismissConfirmation: (() -> Unit)? = null,
    onCancel: ((Booking) -> Unit)? = null
) {
    var filter by rememberSaveable { mutableStateOf("All") }
    var bookingToCancel by remember { mutableStateOf<Booking?>(null) }
    val filteredBookings = bookings.reversed().filter { filter == "All" || it.status == filter }

    if (bookingToCancel != null) {
        AlertDialog(
            onDismissRequest = { bookingToCancel = null },
            title = { Text("Cancel booking?") },
            text = { Text("Are you sure you want to cancel your booking for ${bookingToCancel?.hall}?") },
            confirmButton = {
                TextButton(onClick = {
                    bookingToCancel?.let { onCancel?.invoke(it) }
                    bookingToCancel = null
                }) {
                    Text("Yes, cancel")
                }
            },
            dismissButton = {
                TextButton(onClick = { bookingToCancel = null }) {
                    Text("No, keep it")
                }
            }
        )
    }

    Page("My bookings") {
        if (!confirmationMessage.isNullOrEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(confirmationMessage, modifier = Modifier.weight(1f))
                    TextButton(onClick = { onDismissConfirmation?.invoke() }) {
                        Text("OK")
                    }
                }
            }
        }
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
                        OutlinedButton(onClick = { bookingToCancel = booking }) {
                            Text("Cancel booking")
                        }
                    }
                }
            }
        }
    }
}
