package com.example.pro

import android.os.Bundle
import com.example.betpilot.R
import com.example.betpilot.helpers.helpers.HelperBaseActivity
import com.example.betpilot.helpers.helpers.log
import com.example.betpilot.helpers.helpers.viv
import com.example.betpilot.helpers.openScreen
import com.example.betpilot.websocket.initiateWS
import com.example.pro.khatu.KhatuLoginActivity
import com.example.pro.khatu.value
import com.example.betpilot.state.PREF_URL

class ProActivity : HelperBaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pro)

        viv(R.id.khatu_button)?.setOnClickListener {
            openKhatu()
        }


        initiateWS()

    }

    private fun openKhatu() {
        openScreen(KhatuLoginActivity::class.java)
        finish()
    }

    override fun onStart() {
        super.onStart()

        PREF_URL.value()?.let {
            when (it) {
                "https://khatuexch.com" -> openKhatu()
                else -> log("Unhandled Case: $it")
            }
        }
    }
}