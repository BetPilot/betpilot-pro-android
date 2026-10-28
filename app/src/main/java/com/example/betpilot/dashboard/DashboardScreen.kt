package com.example.betpilot.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.betpilot.*
import com.example.betpilot.helpers.helpers.showSToast
import com.example.betpilot.utils.applyString
import com.example.betpilot.utils.get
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

    var selectedWebsite by remember { mutableStateOf(mySharedPrefs!![PreferenceKeys.WEBSITE] ?: websites.firstOrNull() ?: "") }
    var expanded by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Box(modifier = modifier.fillMaxSize().padding(30.dp)) {
        Button(
            onClick = onUpdateClicked,
            modifier = Modifier.align(Alignment.TopStart),
            contentPadding = PaddingValues(vertical = 10.dp)
        ) {
            Text("Check for update", fontSize = 12.sp)
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Welcome, ${currentUser.id}",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(vertical = 10.dp)
            )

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
                    modifier = Modifier.menuAnchor().fillMaxWidth()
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
        }

        Row(
            modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FloatingActionButton(onClick = {
                myApp?.event("Logout Clicked")
                onLogoutClicked()
            }) {
                Icon(Icons.Default.Logout, contentDescription = "Logout")
            }

            Text(
                text = if (isPilot) "Admin" else "Child",
                style = MaterialTheme.typography.bodyLarge
            )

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
