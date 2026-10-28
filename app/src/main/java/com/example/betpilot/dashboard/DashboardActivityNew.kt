package com.example.betpilot.dashboard

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.Modifier
import com.example.betpilot.UpdateActivity
import com.example.betpilot.helpers.AppLoggedInActivity
import com.example.betpilot.login.LoginActivity
import com.example.betpilot.manage.Footer
import com.example.betpilot.webview.WebviewActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DashboardActivityNew : AppLoggedInActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Scaffold(bottomBar = { Footer() }) { padding ->
                    DashboardScreen(
                        modifier = Modifier.padding(padding),
                        onLogoutClicked = {
                            logout("Logout Clicked")
                            startActivity(Intent(this, LoginActivity::class.java))
                            finish()
                        },
                        onProceedClicked = {
                            startActivity(Intent(this, WebviewActivity::class.java))
                        },
                        onUpdateClicked = {
                            startActivity(Intent(this, UpdateActivity::class.java))
                        }
                    )
                }
            }
        }
    }
}
