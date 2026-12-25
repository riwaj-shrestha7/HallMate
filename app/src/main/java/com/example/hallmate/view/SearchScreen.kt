package com.example.hallmate.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.example.hallmate.model.Hall
import com.example.hallmate.model.sampleHalls

@Composable
fun SearchScreen(onHall: (Hall) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val results = sampleHalls.filter {
        it.name.contains(query, true) || it.city.contains(query, true)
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
        Text("${results.size} results")
        if (results.isEmpty()) Text("No halls match your search.")
        results.forEach { hall -> HallCard(hall) { onHall(hall) } }
    }
}
