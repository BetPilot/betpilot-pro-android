package com.example.betpilot.helpers

import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.example.betpilot.FRC
import com.example.betpilot.MyApplication
import com.example.betpilot.PreferenceKeys.LOGIN_RESPONSE
import com.example.betpilot.PreferenceKeys.LOGIN_TOKEN
import com.example.betpilot.api
import com.example.betpilot.apiUrl
import com.example.betpilot.helpers.authenticated.verifyToken
import com.example.betpilot.isDeveloperOptionsEnabled
import com.example.betpilot.isEnabled
import com.example.betpilot.login.User
import com.example.betpilot.utils.get
import com.example.betpilot.utils.int
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.ktx.remoteConfig
import com.google.gson.Gson
import io.ktor.client.HttpClient
import kotlinx.coroutines.launch
import java.net.UnknownHostException
import javax.inject.Inject

open class AppLoggedInActivity : ComponentActivity() {

    @Inject
    lateinit var prefs: SharedPreferences

    @Inject
    lateinit var ktor: HttpClient


    lateinit var currentUser: User

    val app: MyApplication? get() = application as? MyApplication


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        currentUser = Gson().fromJson(prefs[LOGIN_RESPONSE], User::class.java)

    }

    override fun onResume() {
        super.onResume()

        verifySession()
    }

    fun logout(reason: String) {
        app?.logout(reason = reason, this@AppLoggedInActivity)
    }

    private fun verifySession() {

        lifecycleScope.launch {
            traceCatching {

                require(Firebase.remoteConfig.isEnabled)

                val response = ktor.verifyToken()

                require(response.status == 200)


                app?.event(
                    "Verify Session",
                    mapOf(
                        "status" to true,
                        "isDeveloperOptionsEnabled" to app?.isDeveloperOptionsEnabled
                    )
                )


            }.onFailure {

                app?.event(
                    "Verify Session",
                    mapOf(
                        "status" to false,
                        "isDeveloperOptionsEnabled" to app?.isDeveloperOptionsEnabled
                    )
                )

                logout("Session Verification Failed")
            }

        }
    }


    fun handleException(t: Throwable): Boolean {
        when (t) {
            is UnknownHostException -> {
                showLToast("Check your internet connection")
                return true
            }
        }

        return false
    }
}