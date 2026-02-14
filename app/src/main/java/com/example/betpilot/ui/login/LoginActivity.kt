package com.example.betpilot.ui.login

import android.app.Activity
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.viewModels
import androidx.annotation.StringRes
import androidx.lifecycle.Observer
import com.example.betpilot.DEV_MODE_CLICKER_MAX
import com.example.betpilot.ENABLE_FILL_LOGIN_DETAILS
import com.example.betpilot.ENABLE_INITIATE_LOGIN
import com.example.betpilot.LOGIN_DETAILS_PASSWORD
import com.example.betpilot.LOGIN_DETAILS_USERNAME
import com.example.betpilot.MainActivity
import com.example.betpilot.ROLE_BUTTON_PASSENGER
import com.example.betpilot.ROLE_PASSENGER
import com.example.betpilot.ROLE_PILOT
import com.example.betpilot.databinding.ActivityLoginBinding
import com.example.betpilot.helpers.MLog
import com.example.betpilot.helpers.debugMode
import com.example.betpilot.helpers.helpers.HelperBaseActivity
import com.example.betpilot.helpers.helpers.log
import com.example.betpilot.helpers.helpers.showSToast
import com.example.betpilot.helpers.input
import com.example.betpilot.helpers.openScreen
import com.example.betpilot.helpers.savePassword
import com.example.betpilot.helpers.saveToken
import com.example.betpilot.helpers.saveUserName
import com.example.betpilot.helpers.sharedPrefs
import com.example.betpilot.helpers.showLToast
import com.example.betpilot.loggedInUser
import com.example.betpilot.managers.AppManager
import com.example.betpilot.managers.PreferenceManager
import com.example.betpilot.managers.SessionManager
import com.example.betpilot.state.PREF_APP_OUR_PILOTS
import com.example.betpilot.state.PREF_APP_PASSWORD
import com.example.betpilot.state.PREF_APP_ROLE
import com.example.betpilot.state.PREF_APP_TOKEN
import com.example.betpilot.state.PREF_APP_USERNAME
import com.example.betpilot.toJson
import com.example.pro.button.ButtonLoginActivity
import com.example.pro.khatu.persist
import com.example.pro.khatu.value
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfigSettings
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject

@AndroidEntryPoint
class LoginActivity : HelperBaseActivity() {

    companion object {
        private const val TAG = "LoginActivity"
    }

    private val loginViewModel: LoginViewModel by viewModels()
    private lateinit var binding: ActivityLoginBinding

    @Inject
    lateinit var prefsManager: PreferenceManager

    @Inject
    lateinit var sessionManager: SessionManager

    @Inject
    lateinit var appManager: AppManager

    private var devModeClicker = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        Log.d(TAG, "onCreate() called with: savedInstanceState = $savedInstanceState")
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

//        clearPrefs()

        binding.apply {

            loginHeader.setOnClickListener {
                devModeClicker++
                if(devModeClicker == DEV_MODE_CLICKER_MAX){
                    appManager.setDevMode(true)
                    devModeClicker = 0
                    showSToast("Dev Mode Activated")
                }
            }

            loginViewModel.loginFormState.observe(this@LoginActivity, Observer {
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

                    sharedPrefs.loggedInUser = Json.parseToJsonElement(it.toJson())

                    val welcome = "Welcome, ${it.username}"
                    showSToast(welcome)


                    saveUserName(it.username)
                    savePassword(binding.password.text.toString())
                    saveToken(it.token)

                    it.username.persist(PREF_APP_USERNAME)
                    binding.password.input().persist(PREF_APP_PASSWORD)
                    it.token.persist(PREF_APP_TOKEN)
                    it.role.persist(PREF_APP_ROLE)
                    it.pilots.persist(PREF_APP_OUR_PILOTS)

                    when (it.role) {
                        ROLE_BUTTON_PASSENGER -> proceedButoonLoginActivity()

                        ROLE_PASSENGER, ROLE_PILOT -> proceedMainActivity()

                        else -> log("Role Unknown: ${it.role}")
                    }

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

//            binding.betpilotProButton.setOnClickListener {
//                openScreen(ProActivity::class.java)
//                finish()
//            }

        }

        PREF_APP_TOKEN.value()?.let {
            val role = PREF_APP_ROLE.value()
            when (role) {
                ROLE_BUTTON_PASSENGER -> proceedButoonLoginActivity()
                ROLE_PASSENGER, ROLE_PILOT -> proceedMainActivity()
            }
        }

        setupFirebaseRemoteConfig()

    }

    private fun setupFirebaseRemoteConfig() {
        val remoteConfig: FirebaseRemoteConfig = Firebase.remoteConfig

        if (debugMode) {
            val configSettings = remoteConfigSettings {
                minimumFetchIntervalInSeconds = 2
            }
            remoteConfig.setConfigSettingsAsync(configSettings)
        }

        remoteConfig.fetchAndActivate()
            .addOnCompleteListener(this) { task ->
                log("setupFirebaseRemoteConfig() called with: task = $task")
                log("setupFirebaseRemoteConfig: isSuccessful: ${task.isSuccessful}")
                if (task.isSuccessful) {
                    val updated = task.result
                    Log.d(TAG, "Config params updated: $updated")
                } else {
                }
            }
    }


    private fun proceedMainActivity() {
        log("proceedMainActivity() called")
        openScreen(MainActivity::class.java)
        finish()
    }

    private fun proceedButoonLoginActivity() {
        log("proceedButoonLoginActivity() called")
        openScreen(ButtonLoginActivity::class.java)
        finish()
    }

    private fun initiateLoginProcess() {
        log("initiateLoginProcess() called")
        binding.apply {
            loading.visibility = View.VISIBLE
            loginViewModel.login(username.text.toString(), password.text.toString())
        }
    }

    override fun onStop() {
        log("onStop() called")
        super.onStop()
    }

    override fun onDestroy() {
        log("onDestroy() called")
        super.onDestroy()
    }

    override fun onResume() {
        log("onResume() called")
        super.onResume()
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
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