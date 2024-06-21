package com.example.betpilot.helpers.helpers

import android.util.Log
import com.example.betpilot.helpers.openScreen
import com.example.betpilot.state.PREF_WEBSITE_TOKEN
import com.example.betpilot.websocket.initiateWS
import com.example.pro.button.ButtonDashboardActivity
import com.example.pro.button.ButtonLoginActivity
import com.example.pro.khatu.WebsiteDashboardActivity
import com.example.pro.khatu.KhatuLoginActivity
import com.example.pro.khatu.clearPref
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
                loge("ABORT! Website Token is must. May be session expired.")

                if (this is WebsiteDashboardActivity) {
                    openScreen(KhatuLoginActivity::class.java)
                    showSToast("Please login in website again")
                }
                if (this is ButtonDashboardActivity) {
                    openScreen(ButtonLoginActivity::class.java)
                    showSToast("Please login in website again")
                }
                finish()
            }

        }
    }


    override fun onResume() {
        super.onResume()
        ensureWebsiteToken()

        if(this is WebsiteDashboardActivity){
            initiateWS()
        }
    }

    fun requireWebsiteToken() {
        log("requireWebsiteToken() called")
        PREF_WEBSITE_TOKEN.value() ?: throw WebsiteSessionExpiredException

    }

    fun logoutWebsite() {
        log("logoutWebsite() called")
        PREF_WEBSITE_TOKEN.clearPref()
    }

    fun userLogout(){
        log("userLogout() called")
        logoutWebsite()
        if (this is WebsiteDashboardActivity) {
            openScreen(KhatuLoginActivity::class.java)
        }
        if (this is ButtonDashboardActivity) {
            openScreen(ButtonLoginActivity::class.java)
        }
        showSToast("You are logged out now.")
        finish()
    }
}