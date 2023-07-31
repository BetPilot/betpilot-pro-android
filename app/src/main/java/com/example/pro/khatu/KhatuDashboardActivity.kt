package com.example.pro.khatu

import android.os.Bundle
import com.example.betpilot.R
import com.example.betpilot.helpers.helpers.HelperBaseActivity
import com.example.betpilot.helpers.helpers.vib
import com.example.betpilot.helpers.openScreen
import com.example.betpilot.khatu.startBetBookJob
import com.example.pro.startBalanceJob

class KhatuDashboardActivity : HelperBaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_khatu_dashboard)

        vib(R.id.cricket_button)?.setOnClickListener {
            openScreen(KhatuCricketActivity::class.java)
        }

        startBalanceJob()

        startBetBookJob()
    }
}