package com.example.hallmate.view

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.hallmate.model.Hall
import com.example.hallmate.model.sampleHalls

@Composable
fun SearchScreen(onHall: (Hall) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var sortByPrice by rememberSaveable { mutableStateOf(false) }
    var min300Guests by rememberSaveable { mutableStateOf(false) }
    var selectedCity by rememberSaveable { mutableStateOf("All") }

    val cities = remember { listOf("All") + sampleHalls.map { it.city }.distinct() }

    val filtered = sampleHalls.filter { hall ->
        (hall.name.contains(query, true) || hall.city.contains(query, true)) &&
                (!min300Guests || hall.guests >= 300) &&
                (selectedCity == "All" || hall.city.equals(selectedCity, true))
    }

    val results = if (sortByPrice) {
        filtered.sortedBy { it.price.filter { c -> c.isDigit() }.toIntOrNull() ?: 0 }
    } else {
        filtered
    }

    Page("Book a hall") {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Search by hall or location") },
            trailingIcon = if (query.isNotEmpty()) {
                { TextButton(onClick = { query = "" }) { Text("Clear") } }
            } else null
        )

        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = sortByPrice,
                onClick = { sortByPrice = !sortByPrice },
                label = { Text("Price: Low to High") }
            )
            FilterChip(
                selected = min300Guests,
                onClick = { min300Guests = !min300Guests },
                label = { Text("300+ guests") }
            )
            cities.forEach { city ->
                FilterChip(
                    selected = selectedCity == city,
                    onClick = { selectedCity = city },
                    label = { Text(city) }
                )
            }
        }

        Text("${results.size} results")
        if (results.isEmpty()) Text("No halls match your search.")
        results.forEach { hall -> HallCard(hall) { onHall(hall) } }
    }
}
