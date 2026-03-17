package com.example.betpilot.manage

import android.os.Bundle
import android.widget.TextClock
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.betpilot.BuildConfig
import com.example.betpilot.R
import com.example.betpilot.helpers.AppLoggedInActivity
import com.example.betpilot.login.User
import dagger.hilt.android.AndroidEntryPoint
import io.ktor.client.HttpClient
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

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
                    ManageScreen(ktor)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageScreen(ktor: HttpClient) {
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

    Scaffold(
        topBar = {
            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    "Manage Users ($totalElements)",
                    style = MaterialTheme.typography.headlineMedium
                )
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
                            DropdownMenu(expanded = roleExpanded, onDismissRequest = { roleExpanded = false }) {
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
                            DropdownMenu(expanded = enableExpanded, onDismissRequest = { enableExpanded = false }) {
                                DropdownMenuItem(text = { Text("All") }, onClick = { selectedEnable = null; enableExpanded = false })
                                DropdownMenuItem(text = { Text("Enabled") }, onClick = { selectedEnable = true; enableExpanded = false })
                                DropdownMenuItem(text = { Text("Disabled") }, onClick = { selectedEnable = false; enableExpanded = false })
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
                UserItem(user)
                if (index == users.size - 1 && hasMore && !isLoading) {
                    LaunchedEffect(Unit) {
                        fetchUsers()
                    }
                }
            }
            if (isLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun Footer() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AndroidView(
            factory = { context ->
                TextClock(context).apply {
                    format24Hour = "HH:mm:ss"
                    setTextColor(android.graphics.Color.WHITE)
                    textSize = 7f
                }
            }
        )
        Text(
            text = stringResource(R.string.app_name),
            color = Color.White,
            fontSize = 7.sp
        )
        Text(
            text = "${BuildConfig.VERSION_NAME} (${BuildConfig.GIT_HASH})",
            color = Color.White,
            fontSize = 7.sp
        )
    }
}

@Composable
fun UserItem(user: User) {
    val formattedDate = remember(user.lastLogin) {
        try {
            user.lastLogin?.let {
                val instant = Instant.parse(it)
                val formatter = DateTimeFormatter.ofPattern("h:mm:ss.SSS a, E, MMM d, yyyy")
                    .withZone(ZoneId.systemDefault())
                    .withLocale(Locale.US)
                formatter.format(instant)
            } ?: "N/A"
        } catch (e: Exception) {
            user.lastLogin ?: "N/A"
        }
    }

    val borderColor = when (user.enable) {
        true -> Color(0xFF4CAF50)
        false -> Color(0xFFF44336)
        null -> null
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = borderColor?.let { BorderStroke(3.dp, it) }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(user.id, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    user.room?.let {
                        RoomBadge(room = it)
                    }
                    RoleBadge(role = user.role)
                }
            }
            if (formattedDate != "N/A") {
                Spacer(modifier = Modifier.height(4.dp))
                Text("Last Login: $formattedDate", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun RoomBadge(room: String) {
    Surface(
        color = Color(0xFF607D8B),
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = room.uppercase(),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun RoleBadge(role: String) {
    val color = when (role.lowercase()) {
        "pilot", "admin" -> Color(0xFF2196F3)
        "passenger", "child" -> Color(0xFFFF9800)
        "manager" -> Color(0xFF9C27B0)
        else -> Color.Gray
    }
    Surface(
        color = color,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = role.uppercase(),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
