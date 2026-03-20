package com.example.betpilot.manage

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.betpilot.login.User
import com.example.betpilot.login.toInstant

@Composable
fun UserItem(user: User, onClick: () -> Unit) {
    val lastLoginUIDate = remember(user.lastLogin) {
        user.lastLogin?.toInstant()?.toUIDate()
    }

    val borderColor = when (user.enable) {
        true -> Color(0xFF4CAF50)
        false -> Color(0xFFF44336)
        null -> null
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = borderColor?.let { BorderStroke(2.dp, it) }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(user.id, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (user.room?.isNotEmpty() == true) {
                        RoomBadge(room = user.room)
                    }
                    RoleBadge(role = user.role)
                }
            }
            if (lastLoginUIDate != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("Last Login: $lastLoginUIDate", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
