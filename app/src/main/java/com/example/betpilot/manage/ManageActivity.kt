package com.example.betpilot.manage

import android.app.DatePickerDialog
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.sp
import com.example.betpilot.helpers.AppLoggedInActivity
import com.example.betpilot.helpers.helpers.showSToast
import com.example.betpilot.login.User
import com.example.betpilot.login.WebsitePermission
import com.example.betpilot.login.isLoggedIn
import com.example.betpilot.login.isSuperAdmin
import com.example.betpilot.login.toInstant
import com.example.betpilot.login.validity
import com.example.betpilot.login.validityLeftInDaysText
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.ktx.remoteConfig
import com.example.betpilot.websites
import dagger.hilt.android.AndroidEntryPoint
import io.ktor.client.HttpClient
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Calendar

@AndroidEntryPoint
class ManageActivity : AppLoggedInActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ManageScreen(
                        ktor,
                        onLogout = { logout("User Requested") },
                        currentUser,
                        exceptionHandler = { e -> handleException(e) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageScreen(
    ktor: HttpClient,
    onLogout: () -> Unit,
    currentUser: User,
    exceptionHandler: (e: Throwable) -> Unit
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
                exceptionHandler(e)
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
            user = selectedUser!!,
            ktor = ktor,
            onBack = { changed ->
                selectedUser = null
                if (changed) {
                    fetchUsers(reset = true)
                }
            },
            currentUser
        )
    } else {
        Scaffold(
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
                        IconButton(onClick = onLogout) {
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
                        Footer()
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
        if (room.isEmpty()) {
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
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Footer()
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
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

            OutlinedTextField(
                value = room,
                onValueChange = { room = it },
                label = { Text("Room") },
                modifier = Modifier.fillMaxWidth()
            )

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
                        listOf("pilot", "passenger", "manager", "admin").forEach { r ->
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserDetailsScreen(
    user: User,
    ktor: HttpClient,
    onBack: (changed: Boolean) -> Unit,
    currentUser: User
) {
    BackHandler(onBack = { onBack(false) })
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var editedRole by remember { mutableStateOf(user.role) }
    var editedRoom by remember { mutableStateOf(user.room ?: "") }
    var editedEnable by remember { mutableStateOf(user.enable ?: true) }
    var editedPerms by remember { mutableStateOf(user.perms ?: emptyMap()) }
    var isUpdating by remember { mutableStateOf(false) }

    var showAddDomainDialog by remember { mutableStateOf(false) }
    var newDomainName by remember { mutableStateOf("") }
    var domainMenuExpanded by remember { mutableStateOf(false) }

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

    fun update(updatedToken: String? = null) {
        isUpdating = true
        scope.launch {
            try {
                val res = ktor.updateUser(
                    id = user.id,
                    role = editedRole,
                    enable = editedEnable,
                    room = editedRoom,
                    perms = editedPerms,
                    token = updatedToken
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(user.id) },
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
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Footer()
            }
        }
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


            Spacer(modifier = Modifier.height(16.dp))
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
            Divider()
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
                        PermissionToggle("Fancy", perms.fancy, enabled = perms.enable) { newVal ->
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
                                    val currentExpiry = try {
                                        Instant.parse(perms.expiry)
                                    } catch (e: Exception) {
                                        Instant.now()
                                    }
                                    val calendar = Calendar.getInstance()
                                        .apply { timeInMillis = currentExpiry.toEpochMilli() }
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

            Divider()
            DateDetailRow("Last Login", user.lastLogin?.toInstant())
            DateDetailRow("Updated At", user.updatedAt?.toInstant())
            DetailRow("Updated By", user.updatedBy ?: "N/A")
            if (currentUser.isSuperAdmin()) {
                DetailRow("Tampered", if (user.isTampered == true) "Yes" else "No")
                DetailRow("Integrity Hash", user.integrityHash ?: "N/A")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DetailRow("Logged In", if (user.isLoggedIn()) "Yes" else "No")
                if (user.isLoggedIn()) {
                    TextButton(onClick = { update(updatedToken = "") }) {
                        Text("Logout User")
                    }
                }
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Column {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
fun DateDetailRow(label: String, value: Instant?) {
    value?.toUIDate()?.let {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Badge("${value.daysDiff()} days ago", Color.Red)
            }
            Text(it, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

fun Instant?.daysDiff() = ChronoUnit.DAYS.between(this, Instant.now())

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
