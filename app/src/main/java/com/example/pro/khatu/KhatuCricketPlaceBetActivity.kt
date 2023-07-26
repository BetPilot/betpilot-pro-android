package com.example.pro.khatu

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ballyscorp.onboardingsdk.internal.helpers.vit
import com.example.betpilot.R
import com.example.betpilot.helpers.pString

class KhatuCricketPlaceBetActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_khatu_cricket_place_bet)
    }

    override fun onStart() {
        super.onStart()

        vit(R.id.match_id)?.text = Prefs.MATCH_ID.prefs()
        vit(R.id.match_name)?.text = Prefs.MATCH_NAME.prefs()
    }
}

fun String.prefs() = pString(this)

fun String.save(s: String) = com.example.betpilot.helpers.save(this, s)
fun String.save(i: Int) = save(i.toString())
