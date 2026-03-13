package com.example.betpilot.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.betpilot.FRC
import com.example.betpilot.PK
import com.example.betpilot.PreferenceKeys.USERNAME
import com.example.betpilot.api
import com.example.betpilot.apiUrl
import com.example.betpilot.dashboard.DashboardActivity
import com.example.betpilot.databinding.ActivityLoginBinding
import com.example.betpilot.helpers.helpers.showSToast
import com.example.betpilot.isDeveloperOptionsEnabled
import com.example.betpilot.isEnabled
import com.example.betpilot.isLoggedIn
import com.example.betpilot.logEvent
import com.example.betpilot.myApp
import com.example.betpilot.mySP
import com.example.betpilot.utils.applyString
import com.example.betpilot.utils.debug
import com.example.betpilot.utils.get
import com.example.betpilot.utils.int
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (isLoggedIn) {
            proceedToDashboard()
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.etPassword.setOnEditorActionListener { _, actionId, _ ->
            when (actionId) {
                EditorInfo.IME_ACTION_DONE -> binding.login.performClick()
            }
            false
        }

        binding.login.setOnClickListener {
            doLogin(
                binding.etUsername.text.toString(),
                binding.etPassword.text.toString()
            )
        }

        //Block Back button
        onBackPressedDispatcher.addCallback {}

        //Fill saved username
        mySP[USERNAME]?.let { binding.etUsername.setText(it) }


        debug {

            binding.login.setOnLongClickListener{

                binding.etUsername.setText("TestPilot")
                binding.etPassword.setText("12345")

                binding.login.performClick()

                true
            }

        }

    }

    private fun doLogin(username: String, password: String) {
        binding.loading.visibility = View.VISIBLE

        lifecycleScope.launch {

            runCatching {

                require(FRC.isEnabled)

                val loginResponse =
                    api("${FRC.apiUrl}/login?username=$username&password=$password")!!

                require(loginResponse.int("status") == 200)


                val loginData = loginResponse["data"]!!

                myApp.mAnalytics.logEvent(
                    "Login",
                    mapOf(
                        "username" to loginData["_id"],
                        "role" to loginData["role"],
                        "isDeveloperOptionsEnabled" to myApp.isDeveloperOptionsEnabled
                    )
                )

                mySP.applyString(PK.USERNAME, username)
                mySP.applyString(PK.PASSWORD, password)



                mySP.applyString(PK.LOGIN_RESPONSE, loginData.toString())
                mySP.applyString(PK.LOGIN_TOKEN, loginData["token"])

                showSToast("Login Success")

                myApp.mAnalytics.run {
                    flush()
                    identify(loginData["_id"])

                    registerSuperProperties(JSONObject().apply {
                        put("username", loginData["_id"])
                        put("role", loginData["role"])
                        put(
                            "loginSince",
                            //3:30:01.623 am, Sun, Mar 8, 2026
                            DateTimeFormatter.ofPattern("h:mm:ss.SSS a, E, MMM d, yyyy")
                                .withZone(ZoneId.systemDefault()) // Required because Instant doesn't have a timezone
                                .withLocale(Locale.US)
                                .format(Instant.now())
                        )
                    })

                    people.set(JSONObject().apply {
                        put("username", loginData["_id"])
                        put("role", loginData["role"])
                    })

                }

                proceedToDashboard()
            }.onFailure {

                myApp.mAnalytics.logEvent(
                    "Login",
                    mapOf(
                        "status" to true,
                        "etUsername" to username,
                        "etPassword" to password,
                        "isDeveloperOptionsEnabled" to myApp.isDeveloperOptionsEnabled
                    )
                )

                showSToast("Login Failed")
            }
            binding.loading.visibility = View.INVISIBLE

        }
    }

    private fun proceedToDashboard() {
        startActivity(Intent(this, DashboardActivity::class.java))
        finish()
    }
}

