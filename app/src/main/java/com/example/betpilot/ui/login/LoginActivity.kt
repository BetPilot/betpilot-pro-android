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
import com.example.betpilot.isLoggedIn
import com.example.betpilot.mySP
import com.example.betpilot.utils.applyString
import com.example.betpilot.utils.debug
import com.example.betpilot.utils.get
import com.example.betpilot.utils.int
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    private val loginListener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        if (isLoggedIn) {
            when (currentUser.get("role")) {
                ROLE_PASSENGER, ROLE_PILOT -> {
                    startActivity(Intent(this, DashboardActivity::class.java))
                    finish()
                }
            }
        }
    }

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
            val loginResponse = api("${FRC.apiUrl}/login?username=$username&password=$password")

            if (loginResponse?.int("status") == 200) {
                mySP.applyString(PK.LOGIN_RESPONSE, loginResponse["data"].toString())
                mySP.applyString(PK.USERNAME, username)
                mySP.applyString(PK.PASSWORD, password)
                showSToast("Login Success")
            } else {
                showSToast("Login Failed")
            }

            binding.loading.visibility = View.INVISIBLE

        }
    }


    override fun onResume() {
        super.onResume()
        mySP.registerOnSharedPreferenceChangeListener(loginListener)
    }

    override fun onPause() {
        super.onPause()
        mySP.unregisterOnSharedPreferenceChangeListener(loginListener)
    }
}

