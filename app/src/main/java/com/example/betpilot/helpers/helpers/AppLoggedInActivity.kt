package com.example.betpilot.helpers.helpers

import com.example.betpilot.state.PREF_APP_TOKEN
import com.example.betpilot.websocket.initiateWS
import com.example.pro.khatu.value

open class AppLoggedInActivity : HelperBaseActivity() {

    suspend fun ensureAppTokenWhenBg() {
        log("ensureAppTokenWhenBg() called")
        traceCatching { withMain { ensureAppToken() } }
    }

    private fun ensureAppToken() {
        log("requireWebsiteToken() called")
        traceCatching {
            val result = PREF_APP_TOKEN.value()

            if (result == null) {
                log("ABORT! App Token is must. May be session expired.")
                finish()
            }

        }
    }


    override fun onResume() {
        super.onResume()
        ensureAppToken()

        initiateWS()
    }

}