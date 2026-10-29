package com.example.betpilot.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.betpilot.login.User
import com.example.betpilot.login.WebsitePermission
import com.example.betpilot.login.daysLeft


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
                initialWebsite = null,
                currentUser = User(
                    id = "TestPilot",
                    enable = true,
                    role = "pilot",
                    token = "token",
                    room = "Test",
                    perms = mapOf(
                        "activeDomain" to WebsitePermission(
                            enable = true,
                            matchOdds = true,
                            bookmaker = true,
                            fancy = true,
                            expiry = "2026-12-01T05:00:00.000Z"
                        ),

                        "expiringDomain" to WebsitePermission(
                            enable = true,
                            matchOdds = true,
                            bookmaker = true,
                            fancy = true,
                            expiry = "2026-11-01T05:00:00.000Z"
                        ),

                        "expiredDomain" to WebsitePermission(
                            enable = true,
                            matchOdds = true,
                            bookmaker = true,
                            fancy = true,
                            expiry = "2015-12-01T05:00:00.000Z"
                        )
                    ),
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
    onProceedClicked: (String) -> Unit,
    onUpdateClicked: () -> Unit,
    currentUser: User,
    websites: List<String>,
    initialWebsite: String?
) {

    var website by rememberSaveable { 
        mutableStateOf(initialWebsite ?: websites.firstOrNull() ?: "") 
    }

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
                onClick = onLogoutClicked
            ) {
                Icon(Icons.Default.Logout, contentDescription = "Logout")
            }
        }

        UserDetailsCard(
            id = currentUser.id,
            role = currentUser.role,
            room = currentUser.room,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(currentUser.perms?.toList().orEmpty()) { (domain, perm) ->
                DomainExpiryCard(
                    domain = domain,
                    modifier = Modifier.padding(vertical = 16.dp),
                    onClick = { onProceedClicked(domain) },
                    websitePermission = perm
                )
            }
        }

        OutlinedTextField(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            value = website,
            onValueChange = { website = it},
            readOnly = false,
            label = { Text("Website") },
            leadingIcon = { Text("https://", modifier = Modifier.padding(start = 12.dp)) },
        )

        FloatingActionButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onProceedClicked(website) }
        ) {
            Text("START BETTING")
        }
    }
}

@Composable
fun UserDetailsCard(
    id: String,
    role: String,
    room: String?,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "User ID",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant
                    )

                    Text(
                        text = id,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer
                ) {
                    Text(
                        text = if (role == "pilot") "Admin" else "Child",
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 5.dp
                        ),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            Divider(
                modifier = Modifier.padding(top = 24.dp, bottom = 18.dp),
                color = colors.outlineVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Room",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )

                Text(
                    text = room?.takeIf { it.isNotBlank() } ?: "Not assigned",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DomainExpiryCard(
    domain: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    websitePermission: WebsitePermission
) {
    val daysLeft = websitePermission.daysLeft.toInt()

    val displayDomain = domain ?: "invalid domain"
    val displayDaysLeft = if (daysLeft == null || daysLeft == 0) -1 else daysLeft

    val statusColor = when {
        displayDaysLeft <= 1 -> Color(0xFFD84343)
        displayDaysLeft <= 7 -> Color(0xFFDB8500)
        else -> Color(0xFF2E9B57)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(2.dp, statusColor),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = displayDomain,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )

                Text(
                    text = when{
                        displayDaysLeft <= 0 -> "Expired"
                        displayDaysLeft <= 7 -> "Needs Attention"
                        else -> "Subscription Active"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Vertical separator
            Box(
                modifier = Modifier
                    .height(44.dp)
                    .width(1.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (displayDaysLeft < 0) "0" else "$displayDaysLeft",
                    style = if (displayDaysLeft < 0) {
                        MaterialTheme.typography.titleMedium
                    } else {
                        MaterialTheme.typography.headlineMedium
                    },
                    fontWeight = FontWeight.Medium,
                    color = statusColor
                )

                Text(
                    text = "days left",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
