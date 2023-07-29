package com.example.pro

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.ballyscorp.onboardingsdk.internal.helpers.viv
import com.example.betpilot.R
import com.example.betpilot.helpers.openScreen
import com.example.pro.khatu.KhatuLoginActivity

class ProActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pro)

        viv(R.id.khatu_button)?.setOnClickListener {
            openScreen(KhatuLoginActivity::class.java)
            finish()
        }

    }
}