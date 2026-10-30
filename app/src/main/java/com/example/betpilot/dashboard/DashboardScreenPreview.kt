package com.example.betpilot.dashboard

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.betpilot.login.User
import com.example.betpilot.login.WebsitePermission

@Preview
@Composable
fun DashboardScreenPreview() {
    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface {
            DashboardScreen(
                onLogoutClicked = {},
                onProceedClicked = {},
                onUpdateClicked = {},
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
                websites = listOf("domain1", "domain2"),
                initialWebsite = null,
                onFavIconRequest = { "" },
            )
        }
    }
}