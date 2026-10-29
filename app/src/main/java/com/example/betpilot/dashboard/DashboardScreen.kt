package com.example.betpilot.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.betpilot.DarkPreview
import com.example.betpilot.login.User
import com.example.betpilot.myApp


@Preview
@Composable
fun DashboardScreenPreview() {
    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface {
            DashboardScreen(
                onLogoutClicked = {},
                onProceedClicked = {},
                onUpdateClicked = {},
                websites = listOf("domain1", "domain2"),
                selectedWebsite = null,
                currentUser = User(
                    id = "TestPilot",
                    enable = true,
                    role = "pilot",
                    token = "token",
                    room = "Test",
                    perms = null,
                    lastLogin = "lastLogin",
                    createdAt = "createdAt",
                    updatedAt = "updatedAt",
                    integrityHash = "integrityHash",
                    createdBy = "createdBy",
                    updatedBy = "updatedBy",
                    isTampered = false
                ),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier,
    onLogoutClicked: () -> Unit,
    onProceedClicked: () -> Unit,
    onUpdateClicked: () -> Unit,
    currentUser: User,
    websites: List<String>,
    selectedWebsite: String?
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(30.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            FloatingActionButton(
                onClick = onUpdateClicked,
            ) {
                Icon(Icons.Default.Update, "Update")
            }

            FloatingActionButton(
                onClick = {
                    myApp?.event("Logout Clicked")
                    onLogoutClicked()
                }
            ) {
                Icon(Icons.Default.Logout, contentDescription = "Logout")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {

            Text(
                text = "ID",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(vertical = 10.dp)
            )

            Text(
                text = currentUser.id,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(vertical = 10.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {

            Text(
                text = "Role",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(vertical = 10.dp)
            )

            Text(
                text = if (currentUser.role == "pilot") "Admin" else "Child",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(vertical = 10.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {

            Text(
                text = "Room",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(vertical = 10.dp)
            )

            Text(
                text = currentUser.room!!,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(vertical = 10.dp)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            repeat(2) {
                Text(text = "Line $it")
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            OutlinedTextField(
                value = selectedWebsite ?: websites[0],
                onValueChange = { },
                readOnly = false,
                label = { Text("Website") },
                leadingIcon = { Text("https://", modifier = Modifier.padding(start = 12.dp)) },
            )

            FloatingActionButton(onClick = onProceedClicked) {
                Icon(Icons.Default.Send, contentDescription = "Proceed")
            }
        }
    }
}
