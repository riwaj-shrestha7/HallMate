package com.example.hallmate.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.example.hallmate.model.*

@Composable
fun HallMateApp() {
    var screen by rememberSaveable { mutableStateOf("Home") }
    var hallIndex by rememberSaveable { mutableStateOf(0) }
    var confirmationMsg by rememberSaveable { mutableStateOf<String?>(null) }
    // Kept in memory only: resets when the screen is recreated
    val bookings = remember { mutableStateListOf<Booking>().apply { addAll(sampleBookings) } }
    val hall = sampleHalls[hallIndex]
    val open: (Hall) -> Unit = { hallIndex = sampleHalls.indexOf(it); screen = "Details" }

    BackHandler(screen != "Home") { screen = "Home" }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Orange, background = Navy, surface = Navy, surfaceVariant = CardNavy
    )) {
        Scaffold(bottomBar = {
            NavigationBar {
                listOf(
                    "Home" to Icons.Default.Home,
                    "Bookings" to Icons.Default.DateRange,
                    "Book Hall" to Icons.Default.Event,
                    "Saved" to Icons.Default.Bookmark,
                    "Alerts" to Icons.Default.Notifications
                ).forEach { (name, icon) ->
                    NavigationBarItem(screen == name, { screen = name },
                        icon = { Icon(icon, name) }, label = { Text(name) })
                }
            }
        }) { padding ->
            Box(Modifier.padding(padding)) {
                when (screen) {
                    "Home" -> DashboardScreen(open) { screen = "Book Hall" }
                    "Book Hall" -> SearchScreen(open)
                    "Details" -> DetailsScreen(hall, onBack = { screen = "Home" }) { screen = "Request" }
                    "Request" -> BookingRequestScreen(hall) { event, date ->
                        val id = "HM-%05d".format(124 + bookings.size)
                        bookings.add(Booking(id, hall.name, event, date, "Pending"))
                        confirmationMsg = "Booking request submitted successfully!"
                        screen = "Bookings"
                    }
                    "Bookings" -> MyBookingsScreen(
                        bookings = bookings,
                        confirmationMessage = confirmationMsg,
                        onDismissConfirmation = { confirmationMsg = null },
                        onCancel = { bookings.remove(it) }
                    )
                    else -> Page(screen) { Text("Coming soon") }
                }
            }
        }
    }
}
