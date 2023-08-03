package com.example.pro.khatu

import android.os.Bundle
import com.example.betpilot.R
import com.example.betpilot.helpers.helpers.WebsiteLoggedInActivity
import com.example.betpilot.helpers.helpers.vib
import com.example.betpilot.helpers.helpers.viv
import com.example.betpilot.helpers.openScreen
import com.example.betpilot.state.PREF_SPORT_NAME

class WebsiteDashboardActivity : WebsiteLoggedInActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_khatu_dashboard)

        vib(R.id.cricket_button)?.setOnClickListener {
            openWebsiteCricketScreen()
        }

        if (PREF_SPORT_NAME.value().equals("Cricket", true)) {
            openWebsiteCricketScreen()
        }

//        startBalanceJob()

//        startMarketBetBookJob()

        viv(R.id.fab_logout)?.setOnClickListener {
            userLogout()
        }
    }

    private fun openWebsiteCricketScreen() {
        openScreen(KhatuCricketActivity::class.java)
        "Cricket".persist(PREF_SPORT_NAME)
    }


}