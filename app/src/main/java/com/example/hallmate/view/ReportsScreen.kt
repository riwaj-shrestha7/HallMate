package com.example.hallmate.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hallmate.model.Booking
import com.example.hallmate.model.sampleHalls

private val Teal = Color(0xFF0B5C55)
private val Ink = Color(0xFF0D2450)
private val Green = Color(0xFF0E8A5F)
private val Mint = Color(0xFFD8F3E6)
private val PageBg = Color(0xFFF3F7FC)
private val Red = Color(0xFFC62828)

@Composable
fun ReportsScreen(
    bookings: List<Booking>,
    confirmationMessage: String? = null,
    onDismissConfirmation: () -> Unit = {},
    onCancel: (Booking) -> Unit = {}
) {
    var history by rememberSaveable { mutableStateOf(false) }
    var details by remember { mutableStateOf<Booking?>(null) }
    var toCancel by remember { mutableStateOf<Booking?>(null) }

    val newest = bookings.reversed()
    val current = newest.firstOrNull { it.status == "Pending" || it.status == "Approved" }
    val others = if (history) newest else newest.filter { it != current }

    MaterialTheme(colorScheme = lightColorScheme(primary = Green)) {
        Surface(Modifier.fillMaxSize(), color = PageBg, contentColor = Ink) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Row(
                    Modifier.fillMaxWidth().background(Teal).padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Hall", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Mate", color = Orange, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Default.AccountCircle, "Profile", tint = Color.White)
                }
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("📊 Reports", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("View your current and past bookings")

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TabButton("My Bookings", !history, Modifier.weight(1f)) { history = false }
                        TabButton("Booking History", history, Modifier.weight(1f)) { history = true }
                    }

                    if (!confirmationMessage.isNullOrEmpty()) {
                        Text(confirmationMessage, color = Green)
                        TextButton(onClick = onDismissConfirmation) { Text("OK") }
                    }

                    if (!history) {
                        Text("● Current Booking", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        if (current == null) Text("No current booking.")
                        current?.let {
                            BookingCard(it) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { details = it }, modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = Ink)
                                    ) { Text("View Details") }
                                    Button(
                                        onClick = { toCancel = it }, modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Green)
                                    ) { Text("Cancel Booking") }
                                }
                            }
                        }
                    }

                    Text(if (history) "All Bookings" else "Previous Bookings",
                        fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    if (others.isEmpty()) Text("Nothing here yet.")
                    others.forEach { BookingCard(it) {} }
                }
            }
        }

        details?.let {
            AlertDialog(
                onDismissRequest = { details = null },
                title = { Text(it.hall) },
                text = { Text("ID: ${it.id}\nEvent: ${it.event}\nDate: ${it.date}\nStatus: ${it.status}") },
                confirmButton = { TextButton(onClick = { details = null }) { Text("Close") } }
            )
        }
        toCancel?.let {
            AlertDialog(
                onDismissRequest = { toCancel = null },
                title = { Text("Cancel booking?") },
                text = { Text("Cancel your booking for ${it.hall}?") },
                confirmButton = { TextButton(onClick = { onCancel(it); toCancel = null }) { Text("Yes, cancel") } },
                dismissButton = { TextButton(onClick = { toCancel = null }) { Text("No") } }
            )
        }
    }
}

@Composable
private fun TabButton(text: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick, modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) Ink else Color.White,
            contentColor = if (selected) Color.White else Ink
        )
    ) { Text(text, fontSize = 13.sp) }
}

@Composable
private fun BookingCard(booking: Booking, actions: @Composable () -> Unit) {
    val hall = sampleHalls.find { it.name == booking.hall }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White, contentColor = Ink),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.size(90.dp).background(Color(0xFFCBD5E1), RoundedCornerShape(10.dp)),
                    Alignment.Center) { Text("Photo") }
                Column {
                    Text(booking.hall, fontWeight = FontWeight.Bold)
                    hall?.let {
                        Text("📍 ${it.city}", fontSize = 12.sp)
                        Text("🏷 ${it.price} per day", fontSize = 12.sp)
                    }
                    Text("📅 Event date: ${booking.date}", fontSize = 12.sp)
                    Text(booking.status, fontWeight = FontWeight.Bold,
                        color = if (booking.status == "Rejected") Red else Green)
                }
            }
            actions()
        }
    }
}
