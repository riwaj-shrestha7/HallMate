package com.example.hallmate.view

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.hallmate.model.Hall

@Composable
fun BookingRequestScreen(hall: Hall, onSubmit: (event: String, date: String) -> Unit) {
    var event by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf("") }
    var time by rememberSaveable { mutableStateOf("") }
    var guests by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf("") }

    @Composable
    fun Field(
        value: String,
        label: String,
        type: KeyboardType = KeyboardType.Text,
        singleLine: Boolean = true,
        minLines: Int = 1,
        onChange: (String) -> Unit
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {
                error = ""
                onChange(it)
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = singleLine,
            minLines = minLines,
            label = { Text(label) },
            keyboardOptions = KeyboardOptions(keyboardType = type)
        )
    }

    Page("Request a booking") {
        Text("${hall.name} • ${hall.price}")
        Field(event, "Event type") { event = it }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Wedding", "Birthday", "Reception", "Corporate", "Family event").forEach { type ->
                FilterChip(
                    selected = event == type,
                    onClick = {
                        error = ""
                        event = type
                    },
                    label = { Text(type) }
                )
            }
        }
        Field(date, "Event date (e.g. 18 Jan 2027)") { date = it }
        Field(time, "Start time (e.g. 5:00 PM)") { time = it }
        Field(guests, "Expected guests (max ${hall.guests})", KeyboardType.Number) { guests = it.filter { c -> c.isDigit() } }
        Field(phone, "Contact number", KeyboardType.Phone) { phone = it }
        Field(notes, "Additional requirements", singleLine = false, minLines = 3) { notes = it }
        Text("No payment is taken at this stage.")
        if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val eTrim = event.trim()
                val dTrim = date.trim()
                val tTrim = time.trim()
                val gTrim = guests.trim()
                val pTrim = phone.trim()
                val count = gTrim.toIntOrNull()
                error = when {
                    eTrim.isBlank() || dTrim.isBlank() || tTrim.isBlank() -> "Enter event, date and time."
                    count == null || count !in 1..hall.guests -> "Guests must be 1 to ${hall.guests}."
                    pTrim.filter { it.isDigit() }.length < 10 -> "Enter a valid phone number."
                    else -> ""
                }
                if (error.isEmpty()) onSubmit(eTrim, dTrim)
            }
        ) { Text("Submit booking request") }
    }
}
