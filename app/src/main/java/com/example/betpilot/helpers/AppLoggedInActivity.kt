package com.example.betpilot.helpers

import android.content.SharedPreferences
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.example.betpilot.FRC
import com.example.betpilot.MyApplication
import com.example.betpilot.PreferenceKeys.LOGIN_TOKEN
import com.example.betpilot.api
import com.example.betpilot.apiUrl
import com.example.betpilot.isDeveloperOptionsEnabled
import com.example.betpilot.isEnabled
import com.example.betpilot.utils.get
import com.example.betpilot.utils.int
import io.ktor.client.HttpClient
import kotlinx.coroutines.launch
import javax.inject.Inject

open class AppLoggedInActivity : ComponentActivity() {

    @Inject
    lateinit var prefs: SharedPreferences

    @Inject
    lateinit var ktor: HttpClient

    val app: MyApplication? get() = application as? MyApplication

    override fun onResume() {
        super.onResume()

        verifySession()
    }

    private fun verifySession() {

        lifecycleScope.launch {
            runCatching {

                require(FRC.isEnabled)

                require(api(FRC.apiUrl + "/config?token=" + prefs[LOGIN_TOKEN])!!.int("status") == 200)

                app?.event(
                    "Verify Session",
                    mapOf(
                        "status" to true,
                        "isDeveloperOptionsEnabled" to app?.isDeveloperOptionsEnabled
                    )
                )


            }.onFailure {

                it.printStackTrace()

                app?.event(
                    "Verify Session",
                    mapOf(
                        "status" to false,
                        "isDeveloperOptionsEnabled" to app?.isDeveloperOptionsEnabled
                    )
                )

                app?.logout("Session Verification Failed", this@AppLoggedInActivity)
            }

        }
    }
}