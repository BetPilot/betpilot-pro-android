package com.example.betpilot.helpers.helpers

import com.example.betpilot.helpers.openScreen
import com.example.betpilot.state.PREF_WEBSITE_TOKEN
import com.example.betpilot.websocket.initiateWS
import com.example.pro.khatu.WebsiteDashboardActivity
import com.example.pro.khatu.KhatuLoginActivity
import com.example.pro.khatu.value

open class WebsiteLoggedInActivity : AppLoggedInActivity() {

    suspend fun ensureWebsiteTokenWhenBg() {
        log("ensureWebsiteTokenWhenBg() called")
        traceCatching { withMain { ensureWebsiteToken() } }
    }

    private fun ensureWebsiteToken() {
        log("ensureWebsiteToken() called")
        traceCatching {
            val result = PREF_WEBSITE_TOKEN.value()

            if (result == null) {
                log("ABORT! Website Token is must. May be session expired.")

                showSToast("Please login in website again")
                if (this is WebsiteDashboardActivity) {
                    openScreen(KhatuLoginActivity::class.java)
                }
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