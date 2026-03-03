package com.example.betpilot.ui.login

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.betpilot.FRC
import com.example.betpilot.PK
import com.example.betpilot.PreferenceKeys.USERNAME
import com.example.betpilot.ROLE_PASSENGER
import com.example.betpilot.ROLE_PILOT
import com.example.betpilot.api
import com.example.betpilot.apiUrl
import com.example.betpilot.currentUser
import com.example.betpilot.dashboard.DashboardActivity
import com.example.betpilot.databinding.ActivityLoginBinding
import com.example.betpilot.helpers.helpers.showSToast
import com.example.betpilot.isEnabled
import com.example.betpilot.isLoggedIn
import com.example.betpilot.mySP
import com.example.betpilot.utils.applyString
import com.example.betpilot.utils.debug
import com.example.betpilot.utils.get
import com.example.betpilot.utils.int
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.password.setOnEditorActionListener { _, actionId, _ ->
            when (actionId) {
                EditorInfo.IME_ACTION_DONE -> binding.login.performClick()
            }
            false
        }

        binding.login.setOnClickListener {
            doLogin(
                binding.username.text.toString(),
                binding.password.text.toString()
            )
        }

        //Block Back button
        onBackPressedDispatcher.addCallback {}

        //Fill saved username
        mySP[USERNAME]?.let { binding.username.setText(it) }

        if (isLoggedIn) {
            proceedToDashboard()
        }


        debug {
            binding.login.setOnLongClickListener {
                doLogin(
                    "TestPilot",
                    "12345"
                )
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

                mySP.applyString(PK.USERNAME, username)
                mySP.applyString(PK.PASSWORD, password)

                loginResponse["data"]!!.let {
                    mySP.applyString(PK.LOGIN_RESPONSE, it.toString())
                    mySP.applyString(PK.LOGIN_TOKEN, it["token"])
                }

                showSToast("Login Success")


                proceedToDashboard()
            }.onFailure {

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

