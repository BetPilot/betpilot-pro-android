package com.example.betpilot.manage

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.betpilot.helpers.helpers.showSToast
import com.example.betpilot.login.WebsitePermission
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.ktx.remoteConfig
import com.example.betpilot.websites
import io.ktor.client.HttpClient
import kotlinx.coroutines.launch
import java.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddNewUserScreen(
    ktor: HttpClient,
    onBack: (changed: Boolean) -> Unit
) {
    BackHandler(onBack = { onBack(false) })
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var id by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var room by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("pilot") }
    var perms by remember { mutableStateOf(emptyMap<String, WebsitePermission>()) }
    var passengerCount by remember { mutableStateOf("0") }
    var isCreating by remember { mutableStateOf(false) }

    var domainMenuExpanded by remember { mutableStateOf(false) }
    var showAddDomainDialog by remember { mutableStateOf(false) }
    var newDomainName by remember { mutableStateOf("") }

    if (showAddDomainDialog) {
        AlertDialog(
            onDismissRequest = { showAddDomainDialog = false },
            title = { Text("Add New Domain") },
            text = {
                Column {
                    Box {
                        OutlinedTextField(
                            value = newDomainName,
                            onValueChange = { },
                            readOnly = true,
                            label = { Text("Select Domain") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { domainMenuExpanded = true },
                            trailingIcon = {
                                IconButton(onClick = { domainMenuExpanded = true }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                }
                            }
                        )
                        DropdownMenu(
                            expanded = domainMenuExpanded,
                            onDismissRequest = { domainMenuExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.8f)
                        ) {
                            Firebase.remoteConfig.websites.filter { it !in perms.keys }
                                .forEach { domain ->
                                    DropdownMenuItem(
                                        text = { Text(domain) },
                                        onClick = {
                                            newDomainName = domain
                                            domainMenuExpanded = false
                                        }
                                    )
                                }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newDomainName.isNotEmpty()) {
                        perms = perms.toMutableMap().apply {
                            put(
                                newDomainName, WebsitePermission(
                                    enable = true,
                                    matchOdds = true,
                                    bookmaker = true,
                                    fancy = true,
                                    expiry = Instant.now().plusSeconds(60 * 60 * 24 * 30)
                                        .toString() // Default 30 days
                                )
                            )
                        }
                        newDomainName = ""
                        showAddDomainDialog = false
                    }
                }) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDomainDialog = false }) { Text("Cancel") }
            }
        )
    }

    fun createUsers() {
        if (id.isEmpty()) {
            context.showSToast("ID is required")
            return
        }
        if (password.isEmpty()) {
            context.showSToast("Password is required")
            return
        }
        if (role != "manager" && room.isEmpty()) {
            context.showSToast("Room is required")
            return
        }
        isCreating = true
        scope.launch {
            try {
                // Create the main user
                val res = ktor.addUser(id, role, room, perms, password)
                if (res.status != 200) {
                    context.showSToast("Failed to create user: ${res.message}")
                    isCreating = false
                    return@launch
                }

                // If role is pilot, create passengers
                if (role == "pilot") {
                    val count = passengerCount.toIntOrNull() ?: 0
                    for (i in 1..count) {
                        val passengerId = "$id$i"
                        ktor.addUser(passengerId, "passenger", room, perms, password)
                    }
                }

                context.showSToast("Users created successfully")
                onBack(true)
            } catch (e: Exception) {
                e.printStackTrace()
                context.showSToast("Error: ${e.message}")
            } finally {
                isCreating = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add New User") },
                navigationIcon = {
                    IconButton(onClick = { onBack(false) }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (isCreating) {
                        CircularProgressIndicator(
                            modifier = Modifier.padding(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    } else {
                        IconButton(onClick = { createUsers() }) {
                            Icon(Icons.Default.Check, contentDescription = "Create")
                        }
                    }
                }
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Role",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                var roleExpanded by remember { mutableStateOf(false) }
                Box {
                    FilterChip(
                        selected = true,
                        onClick = { roleExpanded = true },
                        label = { Text(role.uppercase()) },
                        trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) }
                    )
                    DropdownMenu(
                        expanded = roleExpanded,
                        onDismissRequest = { roleExpanded = false }) {
                        listOf("pilot", "passenger", "manager").forEach { r ->
                            DropdownMenuItem(
                                text = { Text(r.uppercase()) },
                                onClick = {
                                    role = r
                                    roleExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = id,
                onValueChange = { id = it },
                label = { Text("User ID") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth()
            )

            if (role != "manager") {
                OutlinedTextField(
                    value = room,
                    onValueChange = { room = it },
                    label = { Text("Room") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (role == "pilot") {
                OutlinedTextField(
                    value = passengerCount,
                    onValueChange = { passengerCount = it },
                    label = { Text("Passenger Count") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Divider()

            if (role != "manager") {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Permissions", style = MaterialTheme.typography.titleMedium)
                    Button(onClick = { showAddDomainDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Domain")
                    }
                }

                perms.forEach { (site, p) ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(site, fontWeight = FontWeight.Bold)
                                IconButton(onClick = {
                                    perms = perms.toMutableMap().apply { remove(site) }
                                }) {
                                    Icon(Icons.Default.Logout, contentDescription = "Remove")
                                }
                            }
                            PermissionToggle(
                                "Match Odds",
                                p.matchOdds,
                                enabled = p.enable
                            ) { newVal ->
                                perms = perms.toMutableMap().apply {
                                    this[site] = p.copy(matchOdds = newVal)
                                }
                            }
                            PermissionToggle(
                                "Bookmaker",
                                p.bookmaker,
                                enabled = p.enable
                            ) { newVal ->
                                perms = perms.toMutableMap().apply {
                                    this[site] = p.copy(bookmaker = newVal)
                                }
                            }
                            PermissionToggle("Fancy", p.fancy, enabled = p.enable) { newVal ->
                                perms = perms.toMutableMap().apply {
                                    this[site] = p.copy(fancy = newVal)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
