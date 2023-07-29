package com.example.pro

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.ballyscorp.onboardingsdk.internal.helpers.log
import com.ballyscorp.onboardingsdk.internal.helpers.viv
import com.example.betpilot.R
import com.example.betpilot.helpers.openScreen
import com.example.pro.khatu.KhatuLoginActivity
import com.example.pro.khatu.value
import com.example.state.PREF_URL

class ProActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pro)

        viv(R.id.khatu_button)?.setOnClickListener {
            openKhatu()
        }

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