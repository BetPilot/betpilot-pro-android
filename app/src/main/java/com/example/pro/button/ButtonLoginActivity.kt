package com.example.pro.button

import android.os.Bundle
import android.widget.EditText
import androidx.lifecycle.lifecycleScope
import com.example.betpilot.BETFAIR_APPKEY
import com.example.betpilot.helpers.helpers.mainDispatcher
import com.example.betpilot.helpers.helpers.traceCatching
import com.example.betpilot.helpers.helpers.vid
import com.example.betpilot.R
import com.example.betpilot.data.MyException
import com.example.betpilot.helpers.clearPrefs
import com.example.betpilot.helpers.devMode
import com.example.betpilot.helpers.helpers.AppLoggedInActivity
import com.example.betpilot.helpers.helpers.ioDispatcher
import com.example.betpilot.helpers.helpers.withMain
import com.example.betpilot.helpers.input
import com.example.betpilot.helpers.openScreen
import com.example.betpilot.helpers.showSToast
import com.example.betpilot.state.PREF_WEBSITE_TOKEN
import com.example.betpilot.ui.login.LoginActivity
import com.example.pro.khatu.persist
import com.example.pro.khatu.value
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.create

@AndroidEntryPoint
class ButtonLoginActivity : AppLoggedInActivity() {

    lateinit var retrofit: Retrofit
    lateinit var api: ButtonRetrofitInt
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_button_login)

        retrofit = ButtonRetrofit.getClient(this@ButtonLoginActivity)
        api = retrofit.create(ButtonRetrofitInt::class.java)

        loginButton?.setOnClickListener {
            doLogin(username?.input(), password?.input())
        }


        findViewById<FloatingActionButton>(R.id.fab_logout)?.setOnClickListener {
            clearPrefs()
            openScreen(LoginActivity::class.java)
            finish()
        }

        PREF_WEBSITE_TOKEN.value()?.let {
            openButtonDashboard()
        }

    }

    val loginButton
        get() = vid<MaterialButton>(R.id.login_button)


    val username
        get() = vid<EditText>(R.id.username)
    val password
        get() = vid<EditText>(R.id.password)

    override fun onStart() {
        super.onStart()
        if (devMode) {
            username?.setText("james2929p@gmail.com")
            password?.setText("Panipat@999")

        }
    }

    private fun doLogin(input: String?, input1: String?) {
        lifecycleScope.launch(ioDispatcher) {
            traceCatching {

                val res = api.login(BETFAIR_APPKEY, input!!, input1!!)

                val loginStatus = res.getAsJsonPrimitive("loginStatus").asString

                if (loginStatus == "SUCCESS") {
                    val sessionToken = res.getAsJsonPrimitive("sessionToken").asString
                    sessionToken.persist(PREF_WEBSITE_TOKEN)
                    openButtonDashboard()
                } else {
                    throw RuntimeException("Login Failed")
                }


            }.onFailure {
                withMain { showSToast("Login Failed") }
            }

        }
    }

    private fun openButtonDashboard() {
        openScreen(ButtonDashboardActivity::class.java)
        finish()
    }
}
