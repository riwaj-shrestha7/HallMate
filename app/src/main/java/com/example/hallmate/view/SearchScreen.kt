package com.example.hallmate.view

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hallmate.model.Hall
import com.example.hallmate.model.sampleHalls

private val Teal = Color(0xFF0B5C55)
private val Ink = Color(0xFF0D2450)
private val Green = Color(0xFF0E8A5F)
private val Mint = Color(0xFFD8F3E6)
private val PageBg = Color(0xFFF3F7FC)

private fun priceOf(hall: Hall) = hall.price.filter { it.isDigit() }.toIntOrNull() ?: 0

@Composable
fun SearchScreen(onHall: (Hall) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var city by rememberSaveable { mutableStateOf("All Locations") }
    var capacity by rememberSaveable { mutableStateOf("Any Capacity") }
    var price by rememberSaveable { mutableStateOf("Any Price") }

    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("saved", Context.MODE_PRIVATE) }
    var saved by remember { mutableStateOf(prefs.getStringSet("halls", emptySet())!!.toSet()) }
    fun toggle(name: String) {
        saved = if (name in saved) saved - name else saved + name
        prefs.edit().putStringSet("halls", saved).apply()
    }

    val results = sampleHalls.filter {
        (it.name.contains(query, true) || it.city.contains(query, true)) &&
            (city == "All Locations" || it.city == city) &&
            (capacity == "Any Capacity" || it.guests >= capacity.filter(Char::isDigit).toInt()) &&
            (price == "Any Price" || priceOf(it) <= price.filter(Char::isDigit).toInt())
    }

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
                    Text("Find Your Perfect\nEvent Hall", fontSize = 24.sp, lineHeight = 30.sp,
                        fontWeight = FontWeight.Bold)
                    Text("Search and book the best halls\nfor your special events.")
                    OutlinedTextField(
                        value = query, onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        shape = RoundedCornerShape(28.dp),
                        leadingIcon = { Icon(Icons.Default.Search, "Search") },
                        placeholder = { Text("Search by hall name, location...") }
                    )
                    Row(Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Dropdown(city, listOf("All Locations") + sampleHalls.map { it.city }.distinct()) { city = it }
                        Dropdown(capacity, listOf("Any Capacity", "100+", "300+", "500+")) { capacity = it }
                        Dropdown(price, listOf("Any Price", "Up to 20000", "Up to 35000", "Up to 50000")) { price = it }
                    }
                    if (results.isEmpty()) Text("No halls match your search.")
                    results.forEach { hall ->
                        val isSaved = hall.name in saved
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White, contentColor = Ink),
                            elevation = CardDefaults.cardElevation(3.dp)
                        ) {
                            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box {
                                    Box(Modifier.fillMaxWidth().height(140.dp)
                                        .background(Color(0xFFCBD5E1), RoundedCornerShape(12.dp)),
                                        Alignment.Center) { Text("Hall photo") }
                                    FilledIconButton(
                                        onClick = { toggle(hall.name) },
                                        modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
                                    ) {
                                        Icon(if (isSaved) Icons.Default.Favorite else Icons.Default.FavoriteBorder, "Save")
                                    }
                                }
                                Text(hall.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text("📍 ${hall.city}, ${hall.guests} guests")
                                Text("🏷 ${hall.price} per day")
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onHall(hall) }, modifier = Modifier.weight(1.6f),
                                        colors = ButtonDefaults.buttonColors(containerColor = Ink)
                                    ) { Text("Book Now") }
                                    Button(
                                        onClick = { toggle(hall.name) }, modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Green)
                                    ) { Text(if (isSaved) "Saved" else "Save") }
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
private fun Dropdown(selected: String, options: List<String>, onSelect: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        AssistChip(
            onClick = { open = true }, label = { Text(selected) },
            trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) }
        )
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { option ->
                DropdownMenuItem(text = { Text(option) }, onClick = { onSelect(option); open = false })
            }
        }
    }
}
