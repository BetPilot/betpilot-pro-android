package com.example.pro.khatu

import android.os.Bundle
import android.widget.EditText
import androidx.lifecycle.lifecycleScope
import com.example.betpilot.helpers.helpers.mainDispatcher
import com.example.betpilot.helpers.helpers.traceCatching
import com.example.betpilot.helpers.helpers.vid
import com.example.betpilot.R
import com.example.betpilot.helpers.devMode
import com.example.betpilot.helpers.helpers.AppLoggedInActivity
import com.example.betpilot.helpers.helpers.HelperBaseActivity
import com.example.betpilot.helpers.helpers.ioDispatcher
import com.example.betpilot.helpers.helpers.withMain
import com.example.betpilot.helpers.input
import com.example.betpilot.helpers.openScreen
import com.example.betpilot.helpers.showSToast
import com.example.betpilot.state.PREF_APP_TOKEN
import com.example.betpilot.state.PREF_WEBSITE_TOKEN
import com.example.betpilot.state.PREF_WEBSITE_USER_ID
import com.example.betpilot.state.PREF_WEBSITE_USER_NAME
import com.example.betpilot.state.PREF_WEBSITE_USER_TYPE_ID
import com.google.android.material.button.MaterialButton
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class KhatuLoginActivity : AppLoggedInActivity() {

    @Inject
    lateinit var khatuLoginApi: KhatuLoginApi

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_khatu_login)


        loginButton?.setOnClickListener {
            doLogin(username?.input(), password?.input())
        }

        PREF_WEBSITE_TOKEN.value()?.let {
            openKhatuDashboard()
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
            username?.setText("Raj00")
//            username?.setText("Ramji")
//            password?.setText("Vineet@123")
            password?.setText("Asdf1234")

        }
    }

    private fun doLogin(input: String?, input1: String?) {
        lifecycleScope.launch(ioDispatcher) {
            traceCatching {
                val res = khatuLoginApi.loginR(input!!, input1!!)
                    .getOrThrow()

                val data = res.data

//                saveToken(data.token)
                data.token.persist(PREF_WEBSITE_TOKEN)

                data.user_id.persist(Prefs.USER_ID)
                data.user_id.persist(PREF_WEBSITE_USER_ID)

                data.user_name.persist(Prefs.USER_NAME)
                data.user_name.persist(PREF_WEBSITE_USER_NAME)

                data.user_type_id.persist(Prefs.USER_TYPE_ID)
                data.user_type_id.persist(PREF_WEBSITE_USER_TYPE_ID)



                withContext(mainDispatcher) {
                    openKhatuDashboard()
                }

            }.onFailure {
                withMain { showSToast("Login Failed") }
            }

        }
    }

    private fun openKhatuDashboard() {
        openScreen(KhatuDashboardActivity::class.java)
        finish()
    }
}

object Prefs {

    val USER_TYPE_ID: String = "user_type_id"
    val MATCH_ID: String = "match_id"
    val MATCH_NAME: String = "match_name"
    val USER_NAME: String = "user_name"
    val USER_ID: String = "user_id"
    val ID: String = "id"

    val WEBSITE_TOKEN = "website_token"

    val APP_TOKEN = "app_token"
}
