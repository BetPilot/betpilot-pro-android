@file:Suppress("AssignedValueIsNeverRead")

package com.example.betpilot.manage

import android.app.DatePickerDialog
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
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.betpilot.AuthenticatedViewModel
import com.example.betpilot.helpers.helpers.showSToast
import com.example.betpilot.login.User
import com.example.betpilot.login.WebsitePermission
import com.example.betpilot.login.isBettingUser
import com.example.betpilot.login.isLoggedIn
import com.example.betpilot.login.isSuperUser
import com.example.betpilot.login.toInstant
import com.example.betpilot.login.validity
import com.example.betpilot.login.validityLeftInDaysText
import com.example.betpilot.websites
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.ktx.remoteConfig
import io.ktor.client.HttpClient
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserDetailsScreen(
    selectedUser: User,
    ktor: HttpClient,
    onBack: (changed: Boolean) -> Unit,
    authViewModel: AuthenticatedViewModel = hiltViewModel()
) {
    BackHandler(onBack = { onBack(false) })
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val currentUser = authViewModel.currentUser

    var editedRole by remember { mutableStateOf(selectedUser.role) }
    var editedRoom by remember { mutableStateOf(selectedUser.room ?: "") }
    var editedEnable by remember { mutableStateOf(selectedUser.enable ?: true) }
    var editedPerms by remember { mutableStateOf(selectedUser.perms ?: emptyMap()) }
    var isUpdating by remember { mutableStateOf(false) }

    var showResetPasswordDialog by remember { mutableStateOf(false) }
    var newPassword by remember { mutableStateOf("") }

    var showAddDomainDialog by remember { mutableStateOf(false) }
    var newDomainName by remember { mutableStateOf("") }
    var domainMenuExpanded by remember { mutableStateOf(false) }

    fun update(updatedToken: String? = null, password: String? = null) {
        isUpdating = true
        scope.launch {
            try {
                val res = ktor.updateUser(
                    id = selectedUser.id,
                    role = editedRole,
                    enable = editedEnable,
                    room = editedRoom,
                    perms = editedPerms,
                    token = updatedToken,
                    password = password
                )
                if (res.status == 200) {
                    context.showSToast("User updated successfully")
                    onBack(true)
                } else {
                    context.showSToast("Update failed: ${res.message}")
                }
            } catch (e: Exception) {
                e.printStackTrace()
                context.showSToast("Update failed: ${e.message}")
            } finally {
                isUpdating = false
            }
        }
    }

    if (showResetPasswordDialog) {
        AlertDialog(
            onDismissRequest = { showResetPasswordDialog = false },
            title = { Text("Reset Password") },
            text = {
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("New Password") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newPassword.isNotEmpty()) {
                        update(password = newPassword)
                        showResetPasswordDialog = false
                        newPassword = ""
                    }
                }) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showResetPasswordDialog = false }) { Text("Cancel") }
            }
        )
    }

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
                            Firebase.remoteConfig.websites.filter { it !in editedPerms.keys }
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
                        editedPerms = editedPerms.toMutableMap().apply {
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(selectedUser.id) },
                navigationIcon = {
                    IconButton(onClick = { onBack(false) }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (isUpdating) {
                        CircularProgressIndicator(
                            modifier = Modifier.padding(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    } else {
                        IconButton(onClick = { update() }) {
                            Icon(Icons.Default.Check, contentDescription = "Save")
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
                    if (editedEnable) "Enabled" else "Disabled",
                    style = MaterialTheme.typography.bodyLarge
                )
                Switch(checked = editedEnable, onCheckedChange = { editedEnable = it })
            }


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
                        label = { Text(editedRole.uppercase()) },
                        trailingIcon = {
                            Icon(
                                Icons.Default.ArrowDropDown,
                                null,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                    )
                    DropdownMenu(
                        expanded = roleExpanded,
                        onDismissRequest = { roleExpanded = false }) {
                        listOf("pilot", "passenger", "manager", "admin").forEach { role ->
                            DropdownMenuItem(
                                text = { Text(role.uppercase()) },
                                onClick = {
                                    editedRole = role
                                    roleExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            if (selectedUser.isBettingUser()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Room",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = editedRoom,
                        onValueChange = { editedRoom = it },
                        singleLine = true
                    )
                }

                Divider()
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
                editedPerms.forEach { (site, perms) ->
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
                                Switch(
                                    checked = perms.enable,
                                    onCheckedChange = { newVal ->
                                        editedPerms = editedPerms.toMutableMap().apply {
                                            this[site] = perms.copy(enable = newVal)
                                        }
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))

                            PermissionToggle(
                                "Match Odds",
                                perms.matchOdds,
                                enabled = perms.enable
                            ) { newVal ->
                                editedPerms = editedPerms.toMutableMap().apply {
                                    this[site] = perms.copy(matchOdds = newVal)
                                }
                            }
                            PermissionToggle(
                                "Bookmaker",
                                perms.bookmaker,
                                enabled = perms.enable
                            ) { newVal ->
                                editedPerms = editedPerms.toMutableMap().apply {
                                    this[site] = perms.copy(bookmaker = newVal)
                                }
                            }
                            PermissionToggle(
                                "Fancy",
                                perms.fancy,
                                enabled = perms.enable
                            ) { newVal ->
                                editedPerms = editedPerms.toMutableMap().apply {
                                    this[site] = perms.copy(fancy = newVal)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                "Expiry",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    perms.validity?.toUIDate() ?: "N/A",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                IconButton(
                                    enabled = perms.enable,
                                    onClick = {
                                        val calendar = Calendar.getInstance()
                                            .apply {
                                                timeInMillis =
                                                    (perms.validity ?: Instant.now()).toEpochMilli()
                                            }
                                        DatePickerDialog(
                                            context,
                                            { _, year, month, dayOfMonth ->
                                                val newCalendar = Calendar.getInstance()
                                                newCalendar.set(year, month, dayOfMonth, 0, 0, 0)
                                                val newExpiry =
                                                    DateTimeFormatter.ISO_INSTANT.format(newCalendar.toInstant())
                                                editedPerms = editedPerms.toMutableMap().apply {
                                                    this[site] = perms.copy(expiry = newExpiry)
                                                }
                                            },
                                            calendar.get(Calendar.YEAR),
                                            calendar.get(Calendar.MONTH),
                                            calendar.get(Calendar.DAY_OF_MONTH)
                                        ).show()
                                    }
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit Expiry")
                                }
                            }

                            Badge(perms.validityLeftInDaysText, Color.Red)
                        }
                    }
                }
            }

            Divider()
            DateDetailRow("Last Login", selectedUser.lastLogin?.toInstant())
            DateDetailRow("Updated At", selectedUser.updatedAt?.toInstant())
            DetailRow("Updated By", selectedUser.updatedBy ?: selectedUser.createdBy ?: "N/A")
            DateDetailRow("Created At", selectedUser.createdAt?.toInstant())
            DetailRow("Created By", selectedUser.createdBy ?: "N/A")
            if (currentUser.isSuperUser()) {
                DetailRow("Tampered", if (selectedUser.isTampered == true) "Yes" else "No")
                DetailRow("Integrity Hash", selectedUser.integrityHash ?: "N/A")
            }

            DetailRow("Logged In", if (selectedUser.isLoggedIn()) "Yes" else "No")

            TextButton(onClick = { showResetPasswordDialog = true }) {
                Text("Reset Password")
            }

            TextButton(onClick = { update(updatedToken = "") }) {
                Text("Logout")
            }
        }
    }
}
