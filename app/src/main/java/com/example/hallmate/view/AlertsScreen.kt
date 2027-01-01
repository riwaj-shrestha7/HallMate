package com.example.hallmate.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hallmate.model.Booking

private val Teal = Color(0xFF0B5C55)
private val Ink = Color(0xFF0D2450)
private val Green = Color(0xFF0E8A5F)
private val PageBg = Color(0xFFF3F7FC)
private val Gold = Color(0xFFE08A00)
private val Red = Color(0xFFC62828)

private data class Style(val title: String, val icon: ImageVector, val color: Color)

private fun styleFor(status: String) = when (status) {
    "Approved" -> Style("Booking approved", Icons.Default.CheckCircle, Green)
    "Rejected" -> Style("Booking rejected", Icons.Default.Cancel, Red)
    else -> Style("Waiting for approval", Icons.Default.Schedule, Gold)
}

@Composable
fun AlertsScreen(bookings: List<Booking>) {
    var filter by rememberSaveable { mutableStateOf("All") }
    val shown = bookings.reversed().filter { filter == "All" || it.status == filter }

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
                    // Banner
                    Row(
                        Modifier.fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(Teal, Green)), RoundedCornerShape(20.dp))
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Notifications", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            Text("${bookings.size} booking update(s)", color = Color.White)
                        }
                        Circle(Icons.Default.NotificationsActive, Color.White, Color.White.copy(alpha = 0.2f), 64)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("All", "Pending", "Approved", "Rejected").forEach {
                            FilterChip(selected = filter == it, onClick = { filter = it }, label = { Text(it) })
                        }
                    }

                    if (shown.isEmpty()) {
                        Column(Modifier.fillMaxWidth().padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally) {
                            Circle(Icons.Default.NotificationsNone, Green, Color(0xFFD8F3E6), 96)
                            Spacer(Modifier.height(12.dp))
                            Text("No notifications yet", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("Your booking updates will appear here.", textAlign = TextAlign.Center)
                        }
                    }

                    shown.forEach { booking ->
                        val style = styleFor(booking.status)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White, contentColor = Ink),
                            elevation = CardDefaults.cardElevation(3.dp)
                        ) {
                            Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Circle(style.icon, style.color, style.color.copy(alpha = 0.12f), 48)
                                Column {
                                    Text(style.title, fontWeight = FontWeight.Bold, color = style.color)
                                    Text(booking.hall, fontWeight = FontWeight.Bold)
                                    Text("${booking.event} • ${booking.date}", fontSize = 13.sp)
                                    Text("Booking ID: ${booking.id}", fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Circle(icon: ImageVector, tint: Color, background: Color, size: Int) {
    Box(Modifier.size(size.dp).background(background, CircleShape), Alignment.Center) {
        Icon(icon, null, tint = tint, modifier = Modifier.size((size / 2).dp))
    }
}
