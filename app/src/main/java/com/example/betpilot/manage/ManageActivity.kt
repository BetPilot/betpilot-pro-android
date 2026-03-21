package com.example.betpilot.manage

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.Modifier
import com.example.betpilot.helpers.AppLoggedInActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ManageActivity : AppLoggedInActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Scaffold(bottomBar = { Footer() }) { padding ->
                    ManageScreen(
                        modifier = Modifier.padding(padding),
                        ktor = ktor,
                        currentUser = currentUser,
                        onLogoutClicked = { logout("User Requested") }
                    )
                }
            }
        }
    }
}
