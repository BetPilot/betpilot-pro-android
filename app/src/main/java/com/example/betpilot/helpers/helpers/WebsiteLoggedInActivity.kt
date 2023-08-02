package com.example.betpilot.helpers.helpers

import android.util.Log
import com.example.betpilot.state.PREF_WEBSITE_TOKEN
import com.example.betpilot.websocket.initiateWS
import com.example.pro.khatu.value

open class WebsiteLoggedInActivity : HelperBaseActivity() {

    suspend fun ensureWebsiteTokenWhenBg() {
        log("ensureWebsiteTokenWhenBg() called")
        traceCatching { withMain { ensureWebsiteToken() } }
    }

    private fun ensureWebsiteToken() {
        log("requireWebsiteToken() called")
        traceCatching {
            val result = PREF_WEBSITE_TOKEN.value()

            if (result == null) {
                log("ABORT! Website Token is must. May be session expired.")
                finish()
            }

        }
    }


    override fun onResume() {
        super.onResume()
        ensureWebsiteToken()

        initiateWS()
    }

    fun requireWebsiteToken() {
        log("requireWebsiteToken() called")
        PREF_WEBSITE_TOKEN.value() ?: throw WebsiteSessionExpiredException

    }
}