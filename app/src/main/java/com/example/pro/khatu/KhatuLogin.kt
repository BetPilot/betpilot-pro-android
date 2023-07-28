package com.example.pro.khatu

import android.os.Bundle
import android.os.PersistableBundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ballyscorp.onboardingsdk.internal.helpers.mainDispatcher
import com.ballyscorp.onboardingsdk.internal.helpers.traceCatching
import com.ballyscorp.onboardingsdk.internal.helpers.vid
import com.ballyscorp.onboardingsdk.internal.helpers.viv
import com.example.betpilot.R
import com.example.betpilot.helpers.devMode
import com.example.betpilot.helpers.input
import com.example.betpilot.helpers.openScreen
import com.example.betpilot.helpers.save
import com.example.betpilot.helpers.saveToken
import com.example.betpilot.helpers.showSToast
import com.example.state.PREF_WEBSITE_TOKEN
import com.example.state.PREF_WEBSITE_USER_ID
import com.example.state.PREF_WEBSITE_USER_NAME
import com.example.state.PREF_WEBSITE_USER_TYPE_ID
import com.google.android.material.button.MaterialButton
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class KhatuLogin : AppCompatActivity() {

    @Inject
    lateinit var khatuLoginApi: KhatuLoginApi

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_khatu_login)


        loginButton?.setOnClickListener {
            doLogin(username?.input(), password?.input())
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
//            loginButton?.text = "Raj00"
            username?.setText("Raj00")
            password?.setText("Asdf1234")

        }
    }

    private fun doLogin(input: String?, input1: String?) {
        lifecycleScope.launch {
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
                    openScreen(KhatuDashboard::class.java)
                    finish()
                }

            }.onFailure {
                showSToast("Login Failed")
            }

        }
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
