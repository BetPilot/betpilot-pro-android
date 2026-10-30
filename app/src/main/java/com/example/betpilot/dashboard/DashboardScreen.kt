package com.example.betpilot.dashboard


import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.betpilot.login.User
import com.example.betpilot.login.daysLeft
import com.example.betpilot.login.isAdmin


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier,
    onLogoutClicked: () -> Unit,
    onProceedClicked: (String) -> Unit,
    onUpdateClicked: () -> Unit,
    currentUser: User,
    initialWebsite: String?,
    onFavIconRequest: (String?) -> String
) {

    var website by rememberSaveable {
        mutableStateOf(initialWebsite ?: "")
    }


    val isPortrait =
        LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT


    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(
                vertical = 10.dp,
                horizontal = 12.dp
            )
    ) {
        if (isPortrait) {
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
                    Row(modifier = Modifier.padding(horizontal = 4.dp)) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout")
                        Spacer(modifier = Modifier.size(5.dp))
                        Text("LOGOUT")
                    }
                }
            }

            val colors = MaterialTheme.colorScheme

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp)
                ,
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colors.surfaceVariant
                )
            ) {
                Column {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 8.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
//                            modifier = Modifier.size(44.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = colors.primaryContainer,
                            contentColor = colors.onPrimaryContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (currentUser.isAdmin()) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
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
                                text = currentUser.id,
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
                                text = currentUser.room?.takeIf { it.isNotBlank() }
                                    ?: "Not assigned",
                                modifier = Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 5.dp
                                ),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }

        Divider()

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(
                currentUser.perms?.toList().orEmpty()
                    .sortedByDescending { it.second.daysLeft }) { (domain, websitePermission) ->

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                ) {

                    val daysLeft = websitePermission.daysLeft.toInt()

                    val displayDomain = domain
                    val displayDaysLeft = if (daysLeft == 0) -1 else daysLeft

                    val statusColor = when {
                        displayDaysLeft <= 1 -> Color(0xFFFF0000)
                        displayDaysLeft <= 7 -> Color(0xFFFF9D00)
                        else -> Color(0xFF2CBE62)
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
//                            .padding(vertical = 5.dp)
                        ,
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(3.dp, statusColor),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        enabled = websitePermission.enable,
                        onClick = {
                            website = domain
                            onProceedClicked(domain)
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = 15.dp,
                                vertical = 12.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(44.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    val fallback = rememberVectorPainter(Icons.Default.Language)

                                    AsyncImage(
                                        model = onFavIconRequest(domain),
                                        placeholder = fallback,
                                        error = fallback,
                                        fallback = fallback,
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
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1
                                )

                                Text(
                                    text = when {
                                        displayDaysLeft <= 0 -> "Expired"
                                        displayDaysLeft <= 7 -> "Needs Attention"
                                        else -> "Active"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 8.sp,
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
                                    style = MaterialTheme.typography.headlineMedium,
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

                    if (!websitePermission.enable) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color.Black.copy(alpha = 0.40f)),
                            contentAlignment = Alignment.Center

                        ) {
                            Text(
                                text = "DISABLED",
                                color = Color.White,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )
                        }
                    }
                }
            }
        }
        Divider()

        OutlinedTextField(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            value = website,
            onValueChange = { website = it },
            readOnly = false,
            label = { Text("URL") },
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

