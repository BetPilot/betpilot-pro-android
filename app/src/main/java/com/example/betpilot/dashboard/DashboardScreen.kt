package com.example.betpilot.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.betpilot.AuthenticatedViewModel
import com.example.betpilot.PreferenceKeys
import com.example.betpilot.helpers.helpers.showSToast
import com.example.betpilot.isPilot
import com.example.betpilot.isWebsiteEnabled
import com.example.betpilot.isWebsiteValidityExpired
import com.example.betpilot.myApp
import com.example.betpilot.mySharedPrefs
import com.example.betpilot.utils.applyString
import com.example.betpilot.utils.get
import com.example.betpilot.websites
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.ktx.remoteConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier,
    onLogoutClicked: () -> Unit,
    onProceedClicked: () -> Unit,
    onUpdateClicked: () -> Unit,
    authenticatedViewModel: AuthenticatedViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val currentUser = authenticatedViewModel.currentUser
    val websites = Firebase.remoteConfig.websites

    var selectedWebsite by remember {
        mutableStateOf(
            mySharedPrefs!![PreferenceKeys.WEBSITE] ?: websites.firstOrNull() ?: ""
        )
    }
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
                text = if (isPilot) "Admin" else "Child",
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


        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = selectedWebsite,
                onValueChange = { selectedWebsite = it },
                readOnly = false,
                label = { Text("Website") },
                leadingIcon = { Text("https://", modifier = Modifier.padding(start = 12.dp)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                websites.forEach { website ->
                    DropdownMenuItem(
                        text = { Text(website) },
                        onClick = {
                            selectedWebsite = website
                            expanded = false
                        }
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            FloatingActionButton(onClick = {
                myApp?.event("Proceed Clicked", mapOf("etUrl" to selectedWebsite))

                if (selectedWebsite !in websites) {
                    context.showSToast("Website not supported")
                } else {
                    mySharedPrefs?.applyString(PreferenceKeys.WEBSITE, selectedWebsite)

                    if (!selectedWebsite.isWebsiteEnabled()) {
                        context.showSToast("Website not enabled")
                    } else {
                        if (selectedWebsite.isWebsiteValidityExpired()) {
                            context.showSToast("Website validity expired")
                        } else {
                            onProceedClicked()
                        }
                    }
                }
            }) {
                Icon(Icons.Default.Send, contentDescription = "Proceed")
            }
        }
    }
}
