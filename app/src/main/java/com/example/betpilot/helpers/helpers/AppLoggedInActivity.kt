package com.example.betpilot.helpers.helpers

import com.example.betpilot.MainActivity
import com.example.betpilot.helpers.openScreen
import com.example.betpilot.state.PREF_APP_TOKEN
import com.example.betpilot.ui.login.LoginActivity
import com.example.betpilot.websocket.initiateWS
import com.example.pro.khatu.value

open class AppLoggedInActivity : HelperBaseActivity() {

    suspend fun ensureAppTokenWhenBg() {
        log("ensureAppTokenWhenBg() called")
        traceCatching { withMain { ensureAppToken() } }
    }

    private fun ensureAppToken() {
        log("ensureAppToken() called")
        traceCatching {
            val result = PREF_APP_TOKEN.value()

            if (result == null) {
                loge("ABORT! App Token is must. May be session expired.")
                if (this is MainActivity) {
                    openScreen(LoginActivity::class.java)
                    showSToast("Please login in app again")
                }
                finish()
            }

        }
    }


    override fun onResume() {
        super.onResume()
        ensureAppToken()

//        initiateWS()
    }

}