package com.example.pro.khatu

import android.os.Bundle
import com.example.betpilot.R
import com.example.betpilot.helpers.helpers.HelperBaseActivity
import com.example.betpilot.helpers.helpers.WebsiteLoggedInActivity
import com.example.betpilot.helpers.helpers.vib
import com.example.betpilot.helpers.openScreen
import com.example.betpilot.khatu.startMarketBetBookJob
import com.example.betpilot.state.PREF_MATCH_ID
import com.example.betpilot.state.PREF_SPORT_NAME

class KhatuDashboardActivity : WebsiteLoggedInActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_khatu_dashboard)

        vib(R.id.cricket_button)?.setOnClickListener {
            openKhatuCricketScreen()
        }

        if (PREF_SPORT_NAME.value().equals("Cricket", true)) {
            openKhatuCricketScreen()
        }

//        startBalanceJob()

//        startMarketBetBookJob()
    }

    private fun openKhatuCricketScreen() {
        openScreen(KhatuCricketActivity::class.java)
        "Cricket".persist(PREF_SPORT_NAME)
    }
}