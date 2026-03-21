package com.example.betpilot.manage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.betpilot.AuthenticatedViewModel
import com.example.betpilot.login.User
import io.ktor.client.HttpClient
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageScreen(
    modifier: Modifier,
    ktor: HttpClient,
    onLogoutClicked: () -> Unit,
    authenticatedViewModel: AuthenticatedViewModel = hiltViewModel()
) {
    var selectedUser by remember { mutableStateOf<User?>(null) }
    var showAddUserScreen by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    var users by remember { mutableStateOf(listOf<User>()) }
    var page by remember { mutableStateOf(1) }
    var totalElements by remember { mutableStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }
    var hasMore by remember { mutableStateOf(true) }

    var selectedRole by remember { mutableStateOf<String?>(null) }
    var selectedEnable by remember { mutableStateOf<Boolean?>(null) }
    var roomQuery by remember { mutableStateOf("") }
    var idQuery by remember { mutableStateOf("") }

    val listState = rememberLazyListState()

    fun fetchUsers(reset: Boolean = false) {
        if (isLoading || (!hasMore && !reset)) return
        isLoading = true
        val targetPage = if (reset) 1 else page

        scope.launch {
            try {
                val response = ktor.getUsers(
                    page = targetPage,
                    role = selectedRole,
                    enable = selectedEnable,
                    room = roomQuery,
                    id = idQuery
                )
                if (response.status == 200 && response.data != null) {
                    val newUsers = response.data.users
                    users = if (reset) newUsers else users + newUsers
                    totalElements = response.data.pagination.totalElements
                    page = targetPage + 1
                    hasMore = newUsers.isNotEmpty() && users.size < totalElements
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        fetchUsers()
    }

    LaunchedEffect(selectedRole, selectedEnable, roomQuery, idQuery) {
        if (roomQuery.isNotEmpty() || idQuery.isNotEmpty()) {
            delay(500) // Debounce for text input
        }
        fetchUsers(reset = true)
    }

    if (showAddUserScreen) {
        AddNewUserScreen(
            ktor = ktor,
            onBack = { changed ->
                showAddUserScreen = false
                if (changed) {
                    fetchUsers(reset = true)
                }
            }
        )
    } else if (selectedUser != null) {
        UserDetailsScreen(
            selectedUser = selectedUser!!,
            ktor = ktor,
            onBack = { changed ->
                selectedUser = null
                if (changed) {
                    fetchUsers(reset = true)
                }
            }
        )
    } else {
        Scaffold(
            modifier = modifier,
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Manage Users",
                            style = MaterialTheme.typography.headlineMedium
                        )

                        Text(
                            "Total Users: $totalElements",
                        )
                    }

                    Row {
                        IconButton(onClick = { showAddUserScreen = true }) {
                            Icon(Icons.Default.Add, contentDescription = "Add User")
                        }
                        IconButton(onClick = onLogoutClicked) {
                            Icon(Icons.Default.Logout, contentDescription = "Logout")
                        }
                    }
                }
            },
            bottomBar = {
                Surface(tonalElevation = 3.dp) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = idQuery,
                                onValueChange = { idQuery = it },
                                label = { Text("Search ID") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = roomQuery,
                                onValueChange = { roomQuery = it },
                                label = { Text("Room") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            var roleExpanded by remember { mutableStateOf(false) }
                            Box {
                                FilterChip(
                                    selected = selectedRole != null,
                                    onClick = { roleExpanded = true },
                                    label = { Text(selectedRole ?: "Role") },
                                    trailingIcon = { Icon(Icons.Default.FilterList, null) }
                                )
                                DropdownMenu(
                                    expanded = roleExpanded,
                                    onDismissRequest = { roleExpanded = false }) {
                                    listOf("All", "pilot", "passenger", "manager").forEach { role ->
                                        DropdownMenuItem(
                                            text = { Text(role) },
                                            onClick = {
                                                selectedRole = if (role == "All") null else role
                                                roleExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            var enableExpanded by remember { mutableStateOf(false) }
                            Box {
                                FilterChip(
                                    selected = selectedEnable != null,
                                    onClick = { enableExpanded = true },
                                    label = { Text(if (selectedEnable == null) "Status" else if (selectedEnable == true) "Enabled" else "Disabled") },
                                    trailingIcon = { Icon(Icons.Default.FilterList, null) }
                                )
                                DropdownMenu(
                                    expanded = enableExpanded,
                                    onDismissRequest = { enableExpanded = false }) {
                                    DropdownMenuItem(
                                        text = { Text("All") },
                                        onClick = { selectedEnable = null; enableExpanded = false })
                                    DropdownMenuItem(
                                        text = { Text("Enabled") },
                                        onClick = { selectedEnable = true; enableExpanded = false })
                                    DropdownMenuItem(
                                        text = { Text("Disabled") },
                                        onClick = {
                                            selectedEnable = false; enableExpanded = false
                                        })
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        ) { padding ->
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(users) { index, user ->
                    UserItem(user, onClick = { selectedUser = user })
                    if (index == users.size - 1 && hasMore && !isLoading) {
                        LaunchedEffect(Unit) {
                            fetchUsers()
                        }
                    }
                }
                if (isLoading) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                        }
                    }
                }
            }
        }
    }
}
