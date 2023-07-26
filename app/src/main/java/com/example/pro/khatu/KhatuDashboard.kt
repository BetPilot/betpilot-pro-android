package com.example.pro.khatu

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import com.ballyscorp.onboardingsdk.internal.helpers.vid
import com.example.betpilot.R
import com.example.betpilot.helpers.openScreen

class KhatuDashboard : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_khatu_dashboard)

        vid<Button>(R.id.cricket_button)?.setOnClickListener {
            openScreen(KhatuCricketActivity::class.java)
            finish()
        }
    }
}