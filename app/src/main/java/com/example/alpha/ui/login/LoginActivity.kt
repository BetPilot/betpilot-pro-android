package com.example.alpha.ui.login

import android.app.Activity
import androidx.lifecycle.Observer
import android.os.Bundle
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.viewModels
import androidx.navigation.fragment.findNavController
import com.example.alpha.ENABLE_FILL_LOGIN_DETAILS
import com.example.alpha.ENABLE_INITIATE_LOGIN
import com.example.alpha.LOGIN_DETAILS_PASSWORD
import com.example.alpha.LOGIN_DETAILS_USERNAME
import com.example.alpha.MainActivity
import com.example.alpha.databinding.ActivityLoginBinding

import com.example.alpha.helpers.MLog
import com.example.alpha.helpers.log
import com.example.alpha.helpers.openScreen
import com.example.alpha.helpers.saveBoss
import com.example.alpha.helpers.saveIsBoss
import com.example.alpha.helpers.savePassword
import com.example.alpha.helpers.saveUserName
import com.example.alpha.helpers.showLToast
import com.example.alpha.managers.PreferenceManager
import com.example.alpha.managers.SessionManager
import com.example.alpha.toJson
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class LoginActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "LoginActivity"
    }

    private val loginViewModel: LoginViewModel by viewModels()
    private lateinit var binding: ActivityLoginBinding

    @Inject
    lateinit var prefsManager: PreferenceManager
    @Inject
    lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        Log.d(TAG, "onCreate() called with: savedInstanceState = $savedInstanceState")
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.apply {
            loginViewModel.loginFormState.observe(this@LoginActivity, Observer {
//                MLog.d(TAG, "observe() called with loginFormState: $it")
                val loginState = it ?: return@Observer

                // disable login button unless both username / password is valid
                login.isEnabled = loginState.isDataValid

                if (loginState.usernameError == null) {
                    usernameLayout.isErrorEnabled = false
                } else {
                    usernameLayout.error = getString(loginState.usernameError)
                }
                if (loginState.passwordError == null) {
                    passwordLayout.isErrorEnabled = false
                } else {
                    passwordLayout.error = getString(loginState.passwordError)
                }
            })

            loginViewModel.loginResult.observe(this@LoginActivity, Observer {
                MLog.d(TAG, "observe() called with loginResult: $it")
                val loginResult = it ?: return@Observer

                loading.visibility = View.INVISIBLE
                if (loginResult.error != null) {
                    showLoginFailed(loginResult.error)
                }
                if (loginResult.success != null) {
                    prefsManager.hasSeenFirstTimeJourney()
                    sessionManager.addSession(loginResult.success)

                    setResult(Activity.RESULT_OK)

                    //Complete and destroy login activity once successful
                    finish()
                }
            })

            loginViewModel._loginResultNew.observe(this@LoginActivity) {
                log(it.toJson())
                if (it == null) showLToast("Login Failed")
                else {
                    val welcome = "Welcome, ${it.username}"
                    showLToast(welcome)


                    saveUserName(it.username)
                    saveIsBoss(it.isBoss)
                    savePassword(binding.password.text.toString())
                    if (!it.isBoss) {
                        saveBoss(it.boss)
                    }

                    proceedMainActivity()
                }

            }

            username.afterTextChanged {
                loginViewModel.loginDataChanged(
                    username.text.toString(),
                    password.text.toString()
                )
            }

            password.apply {
                afterTextChanged {
                    loginViewModel.loginDataChanged(
                        username.text.toString(),
                        password.text.toString()
                    )
                }

                setOnEditorActionListener { _, actionId, _ ->
                    when (actionId) {
                        EditorInfo.IME_ACTION_DONE ->
                            loginViewModel.login(
                                username.text.toString(),
                                password.text.toString()
                            )
                    }
                    false
                }

                login.setOnClickListener {
                    initiateLoginProcess()
                }
            }

            onBackPressedDispatcher.addCallback {
                MLog.d(TAG, "Back Button Pressed")
            }

        }

    }


    private fun proceedMainActivity() {
        openScreen(MainActivity::class.java)
        finish()
    }

    private fun initiateLoginProcess() {
        binding.apply {
            loading.visibility = View.VISIBLE
            loginViewModel.login(username.text.toString(), password.text.toString())
        }
    }

    override fun onStop() {
        MLog.d(TAG, "onStop() called")
        super.onStop()
    }

    override fun onDestroy() {
        MLog.d(TAG, "onDestroy() called")
        super.onDestroy()
    }

    override fun onResume() {
        MLog.d(TAG, "onResume() called")
        super.onResume()

        if (ENABLE_FILL_LOGIN_DETAILS) {
            binding.apply {
                username.setText(LOGIN_DETAILS_USERNAME)
                password.setText(LOGIN_DETAILS_PASSWORD)
            }
            if (ENABLE_INITIATE_LOGIN) {
                initiateLoginProcess()
            }
        }
    }

    private fun showLoginFailed(@StringRes errorString: Int) {
        Toast.makeText(applicationContext, errorString, Toast.LENGTH_SHORT).show()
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