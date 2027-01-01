package com.example.hallmate.view

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hallmate.model.Booking
import com.example.hallmate.model.Hall
import com.example.hallmate.model.sampleHalls
import com.example.hallmate.repo.UserRepoImpl
import com.example.hallmate.viewmodel.UserViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val Blue = Color(0xFFA9B8E8)

private fun dateOf(text: String): Date? =
    runCatching { SimpleDateFormat("d MMM yyyy", Locale.US).parse(text) }.getOrNull()

private fun priceOf(hallName: String): Int =
    sampleHalls.find { it.name == hallName }?.price?.filter { it.isDigit() }?.toIntOrNull() ?: 0

private fun lakh(amount: Int) = "%.1f".format(amount / 100000.0)

@Composable
fun DashboardScreen(
    onHall: (Hall) -> Unit,
    onProfile: () -> Unit = {},
    bookings: List<Booking> = emptyList(),
    onStatus: (Booking, String) -> Unit = { _, _ -> },
    onBrowse: () -> Unit
) {
    val context = LocalContext.current
    val userViewModel = remember { UserViewModel(UserRepoImpl()) }
    val user = FirebaseAuth.getInstance().currentUser
    var isAdmin by remember { mutableStateOf(false) }

    LaunchedEffect(user?.uid) {
        val uid = user?.uid ?: return@LaunchedEffect
        FirebaseDatabase.getInstance().getReference("users").child(uid).child("role").get()
            .addOnSuccessListener { isAdmin = it.value == "Admin" }
    }

    fun logout() {
        userViewModel.logout()
        context.startActivity(Intent(context, LoginActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
    }

    if (isAdmin) {
        Column(Modifier.fillMaxSize().background(Navy)) {
            Row(Modifier.padding(horizontal = 16.dp)) {
                TextButton(onClick = onProfile) { Text("My profile") }
                TextButton(onClick = { logout() }) { Text("Logout") }
            }
            Box(Modifier.weight(1f)) { AdminContent(bookings, onStatus) }
        }
    } else {
        Page("Find your perfect venue") {
            Text("Book beautiful halls for your special moments.")
            Text("Logged in as ${user?.email ?: ""}")
            Button(onClick = onBrowse) { Text("Browse all halls") }
            Text("Popular halls")
            HallCard(sampleHalls.first()) { onHall(sampleHalls.first()) }
            OutlinedButton(onClick = onProfile) { Text("My profile") }
            OutlinedButton(onClick = { logout() }) { Text("Logout") }
        }
    }
}

@Composable
private fun AdminContent(bookings: List<Booking>, onStatus: (Booking, String) -> Unit) {
    val approved = bookings.filter { it.status == "Approved" }
    val monthKey = SimpleDateFormat("yyyy-MM", Locale.US)
    val months = (5 downTo 0).map { back ->
        val calendar = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, -back)
        }
        val key = monthKey.format(calendar.time)
        val total = approved
            .filter { b -> dateOf(b.date)?.let { monthKey.format(it) } == key }
            .sumOf { priceOf(it.hall) }
        SimpleDateFormat("MMM", Locale.US).format(calendar.time) to total
    }
    val today = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.time
    val upcoming = bookings
        .filter { b -> b.status != "Rejected" && dateOf(b.date)?.before(today) == false }
        .sortedBy { dateOf(it.date) }
    val booked = approved.map { it.hall }.distinct().size * 100 / sampleHalls.size

    Column(
        Modifier.fillMaxSize().background(Navy).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row {
            Text("Hall", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Mate", color = Orange, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Text("Dashboard", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(SimpleDateFormat("EEEE, d MMMM yyyy", Locale.US).format(Date()), color = Blue)

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Stat("Revenue (${months.last().first})", "NPR ${lakh(months.last().second)} lakh", Modifier.weight(1f))
            Stat("Bookings", "${bookings.size}", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Stat("Pending", "${bookings.count { it.status == "Pending" }}", Modifier.weight(1f))
            Stat("Halls booked", "$booked%", Modifier.weight(1f))
        }

        Panel {
            Text("Monthly revenue (NPR lakh)", color = Color.White, fontWeight = FontWeight.Bold)
            val max = months.maxOf { it.second }.coerceAtLeast(1)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                months.forEachIndexed { index, (name, total) ->
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(lakh(total), color = Color.White, fontSize = 12.sp)
                        Box(
                            Modifier.width(28.dp).height((2 + 70 * total / max).dp)
                                .background(if (index == 5) Orange else Blue)
                        )
                        Text(name, color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }

        Panel {
            Text("Upcoming events", color = Color.White, fontWeight = FontWeight.Bold)
            if (upcoming.isEmpty()) Text("No upcoming events.", color = Blue)
            upcoming.forEach { booking ->
                HorizontalDivider(color = Blue.copy(alpha = 0.2f))
                Text("${booking.event} • ${booking.hall}", color = Color.White)
                Text("${booking.date}  •  ${booking.status}", color = Blue, fontSize = 13.sp)
                if (booking.status == "Pending") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onStatus(booking, "Approved") },
                            colors = ButtonDefaults.buttonColors(containerColor = Orange)
                        ) { Text("Approve") }
                        OutlinedButton(onClick = { onStatus(booking, "Rejected") }) {
                            Text("Reject", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Stat(label: String, value: String, modifier: Modifier) {
    Panel(modifier) {
        Text(label, color = Blue, fontSize = 13.sp)
        Text(value, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun Panel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardNavy),
        border = BorderStroke(1.dp, Blue.copy(alpha = 0.2f))
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}
