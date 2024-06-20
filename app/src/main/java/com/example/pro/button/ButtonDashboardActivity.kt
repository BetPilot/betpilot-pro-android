package com.example.pro.button

import android.os.Bundle
import android.widget.EditText
import androidx.lifecycle.lifecycleScope
import com.example.betpilot.helpers.helpers.mainDispatcher
import com.example.betpilot.helpers.helpers.traceCatching
import com.example.betpilot.helpers.helpers.vid
import com.example.betpilot.R
import com.example.betpilot.helpers.devMode
import com.example.betpilot.helpers.helpers.AppLoggedInActivity
import com.example.betpilot.helpers.helpers.WebsiteLoggedInActivity
import com.example.betpilot.helpers.helpers.ioDispatcher
import com.example.betpilot.helpers.helpers.viv
import com.example.betpilot.helpers.helpers.withMain
import com.example.betpilot.helpers.input
import com.example.betpilot.helpers.openScreen
import com.example.betpilot.helpers.showSToast
import com.example.betpilot.state.PREF_WEBSITE_TOKEN
import com.example.pro.khatu.value
import com.google.android.material.button.MaterialButton
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AndroidEntryPoint
class ButtonDashboardActivity : WebsiteLoggedInActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_khatu_dashboard)

        viv(R.id.fab_logout)?.setOnClickListener {
            userLogout()
        }


    }

    val loginButton
        get() = vid<MaterialButton>(R.id.login_button)


    val username
        get() = vid<EditText>(R.id.username)
    val password
        get() = vid<EditText>(R.id.password)

    override fun onStart() {
        super.onStart()
    }

}
