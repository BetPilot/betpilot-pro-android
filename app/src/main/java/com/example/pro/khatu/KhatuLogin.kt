package com.example.pro.khatu

import android.os.Bundle
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ballyscorp.onboardingsdk.internal.helpers.traceCatching
import com.ballyscorp.onboardingsdk.internal.helpers.vid
import com.ballyscorp.onboardingsdk.internal.helpers.viv
import com.example.betpilot.R
import com.example.betpilot.helpers.input
import com.example.betpilot.helpers.save
import com.example.betpilot.helpers.saveToken
import com.example.betpilot.helpers.showSToast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class KhatuLogin : AppCompatActivity() {

    @Inject
    lateinit var khatuLoginApi: KhatuLoginApi

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_khatu_login)

        viv(R.id.login_button)?.setOnClickListener {
            doLogin(vid<EditText>(R.id.username)?.input(), vid<EditText>(R.id.password)?.input())
        }

    }

    private fun doLogin(input: String?, input1: String?) {
        lifecycleScope.launch {
            traceCatching {
                val res = khatuLoginApi.login("Raj00", "Asdf1234")
                    .getOrThrow()

                val data = res.data

                saveToken(data.token)
                save(Prefs.USER_ID, data.user_id)
                save(Prefs.USER_NAME, data.user_name)

            }.onFailure {
                showSToast("Login Failed")
            }

        }
    }
}

object Prefs {

    val USER_NAME: String = "user_name"
    val USER_ID: String = "user_id"
    val ID: String = "id"
}
