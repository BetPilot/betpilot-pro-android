package com.example.betpilot.manage

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RoleBadge(role: String) {
    val color = when (role.lowercase()) {
        "pilot", "admin" -> Color(0xFF2196F3)
        "passenger", "child" -> Color(0xFFFF9800)
        "manager" -> Color(0xFF9C27B0)
        else -> Color.Companion.Gray
    }
    Surface(
        color = color,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = role.uppercase(),
            modifier = Modifier.Companion.padding(horizontal = 8.dp, vertical = 2.dp),
            color = Color.Companion.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Companion.Bold
        )
    }
}