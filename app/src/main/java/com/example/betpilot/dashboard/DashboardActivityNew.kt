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
import com.example.betpilot.PreferenceKeys
import com.example.betpilot.UpdateActivity
import com.example.betpilot.helpers.AppLoggedInActivity
import com.example.betpilot.helpers.helpers.showSToast
import com.example.betpilot.isWebsiteEnabled
import com.example.betpilot.isWebsiteValidityExpired
import com.example.betpilot.login.LoginActivity
import com.example.betpilot.manage.Footer
import com.example.betpilot.myApp
import com.example.betpilot.mySharedPrefs
import com.example.betpilot.utils.applyString
import com.example.betpilot.utils.get
import com.example.betpilot.websites
import com.example.betpilot.webview.WebviewActivity
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.ktx.remoteConfig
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
                            myApp.event("Logout Clicked")
                            logout("Logout Clicked")
                            startActivity(Intent(this, LoginActivity::class.java))
                            finish()
                        },
                        onProceedClicked = {
                            myApp.event("Proceed Clicked", mapOf("etUrl" to it))

                            if (it !in Firebase.remoteConfig.websites) {
                                showSToast("Website not supported")
                            } else {
                                mySharedPrefs?.applyString(PreferenceKeys.WEBSITE, it)

                                if (!it.isWebsiteEnabled()) {
                                    showSToast("Website not enabled")
                                } else {
                                    if (it.isWebsiteValidityExpired()) {
                                        showSToast("Website validity expired")
                                    } else {
                                        startActivity(Intent(this, WebviewActivity::class.java))
                                    }
                                }
                            }
                        },
                        onUpdateClicked = {
                            startActivity(Intent(this, UpdateActivity::class.java))
                        },
                        currentUser = currentUser,
                        websites = Firebase.remoteConfig.websites,
                        initialWebsite = mySharedPrefs!![PreferenceKeys.WEBSITE] ?: "",
                        onFavIconRequest = {
                            "https://$it/favicon.ico"
                        },
                    )
                }
            }
        }
    }
}
