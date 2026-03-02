package com.example.betpilot.ui.login

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.betpilot.FRC
import com.example.betpilot.MainActivity
import com.example.betpilot.PK
import com.example.betpilot.ROLE_PASSENGER
import com.example.betpilot.ROLE_PILOT
import com.example.betpilot.api
import com.example.betpilot.apiUrl
import com.example.betpilot.currentUser
import com.example.betpilot.databinding.ActivityLoginBinding
import com.example.betpilot.helpers.helpers.showSToast
import com.example.betpilot.isLoggedIn
import com.example.betpilot.mySP
import com.example.betpilot.utils.applyString
import com.example.betpilot.utils.debug
import com.example.betpilot.utils.get
import com.example.betpilot.utils.int
import com.example.betpilot.utils.string
import com.example.betpilot.utils.stringify
import com.example.betpilot.utils.toJsonElement
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.jsonObject

@AndroidEntryPoint
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    private val loginListener = SharedPreferences.OnSharedPreferenceChangeListener { sp, key ->
        if (key == PK.loginResponse) {
            if (isLoggedIn) {
                when (currentUser.string("role")) {
                    ROLE_PASSENGER, ROLE_PILOT -> {
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    }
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

        onBackPressedDispatcher.addCallback {}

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
                mySP.applyString(PK.loginResponse, loginResponse["data"].toString())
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

/**
 * Extension function to simplify setting an afterTextChanged action to EditText components.
 */
fun EditText.afterTextChanged(afterTextChanged: (String) -> Unit) {
    this.addTextChangedListener(object : TextWatcher {
        override fun afterTextChanged(editable: Editable?) {
            afterTextChanged.invoke(editable.toString())
        }

        override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}

        override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}
    })
}