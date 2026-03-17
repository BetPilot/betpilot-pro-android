package com.example.betpilot.ui.login

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.betpilot.BuildConfig
import com.example.betpilot.FRC
import com.example.betpilot.PK
import com.example.betpilot.PreferenceKeys.USERNAME
import com.example.betpilot.currentUser
import com.example.betpilot.dashboard.DashboardActivity
import com.example.betpilot.databinding.ActivityLoginBinding
import com.example.betpilot.helpers.helpers.showSToast
import com.example.betpilot.isDeveloperOptionsEnabled
import com.example.betpilot.isEnabled
import com.example.betpilot.isLoggedIn
import com.example.betpilot.login
import com.example.betpilot.models.BaseRes
import com.example.betpilot.models.LoginRes
import com.example.betpilot.myApp
import com.example.betpilot.mySP
import com.example.betpilot.utils.applyString
import com.example.betpilot.utils.debug
import com.example.betpilot.utils.get
import dagger.hilt.android.AndroidEntryPoint
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class LoginActivity : AppCompatActivity() {

    @Inject
    lateinit var ktor: HttpClient

    private lateinit var binding: ActivityLoginBinding

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (isLoggedIn) {
            proceedToNextScreen()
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


        if (BuildConfig.DEBUG) {

            binding.login.setOnLongClickListener {

                binding.etUsername.setText("TestPilot")
                binding.etPassword.setText("12345")

                binding.login.performClick()

                true
            }

            binding.loginHeader.setOnLongClickListener {
                binding.etUsername.setText("superuser")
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

                val response = ktor.login(username, password)

                require(response.data != null)
                require(response.data.enable)

                myApp.login(response.data)

                mySP.applyString(PK.USERNAME, username)
                mySP.applyString(PK.PASSWORD, password)

                showSToast("Login Success")
                proceedToNextScreen()
            }.onFailure {

                it.printStackTrace()

                myApp.event(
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

    private fun proceedToNextScreen() {
        when (currentUser.role) {
            "manager", "superuser" -> proceedToManageView()
            "pilot", "passenger", "admin", "child" -> proceedToDashboard()
            else -> showSToast("Invalid role")
        }
    }

    private fun proceedToManageView() {
        startActivity(Intent(this, DashboardActivity::class.java))
        finish()
    }

    private fun proceedToDashboard() {
        startActivity(Intent(this, DashboardActivity::class.java))
        finish()
    }
}

