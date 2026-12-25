package com.example.hallmate.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hallmate.model.Hall

val Orange = Color(0xFFF7941D)
val Navy = Color(0xFF0A1020)
val CardNavy = Color(0xFF141C30)

@Composable
fun Page(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("HallMate", color = Orange, fontWeight = FontWeight.Bold)
        Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        content()
    }
}

@Composable
fun Photo() {
    Box(Modifier.fillMaxWidth().height(140.dp).background(Color(0xFF414A5C)), Alignment.Center) {
        Text("Hall photo")
    }
}

// Name sits below the photo, so text never overlaps
@Composable
fun HallCard(hall: Hall, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Photo()
        Column(Modifier.padding(12.dp)) {
            Text(hall.name, fontWeight = FontWeight.Bold)
            Text("${hall.city} • ${hall.guests} guests")
            Text(hall.price, color = Orange)
        }
    }
}
