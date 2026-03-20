package com.example.betpilot.manage

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.Modifier
import com.example.betpilot.helpers.AppLoggedInActivity
import dagger.hilt.android.AndroidEntryPoint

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
                        ktor = ktor,
                        onLogout = { logout("User Requested") },
                        currentUser = currentUser,
                        exceptionHandler = { e -> handleException(e) }
                    )
                }
            }
        }
    }
}
