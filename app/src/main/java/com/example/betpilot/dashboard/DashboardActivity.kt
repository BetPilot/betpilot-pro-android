@file:Suppress("PrivatePropertyName, SetTextI18n")

package com.example.betpilot.dashboard

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.betpilot.BuildConfig
import com.example.betpilot.BuildConfig.GIT_HASH
import com.example.betpilot.BuildConfig.VERSION_NAME
import com.example.betpilot.DEV_ROOM
import com.example.betpilot.FRC
import com.example.betpilot.PreferenceKeys
import com.example.betpilot.UpdateActivity
import com.example.betpilot.api
import com.example.betpilot.apiUrl
import com.example.betpilot.currentUser
import com.example.betpilot.databinding.ActivityDashboardBinding
import com.example.betpilot.helpers.helpers.showSToast
import com.example.betpilot.isDeveloperOptionsEnabled
import com.example.betpilot.isEnabled
import com.example.betpilot.isPilot
import com.example.betpilot.isWebsiteEnabled
import com.example.betpilot.isWebsiteValidityExpired
import com.example.betpilot.login.LoginActivity
import com.example.betpilot.myApp
import com.example.betpilot.mySharedPrefs
import com.example.betpilot.utils.applyString
import com.example.betpilot.utils.get
import com.example.betpilot.utils.int
import com.example.betpilot.websites
import com.example.betpilot.webview.WebviewActivity
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.ktx.remoteConfig
import kotlinx.coroutines.launch

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var SELECTED_WEBSITE: String


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.footerRight.text = "$VERSION_NAME ($GIT_HASH)"

        if (BuildConfig.DEBUG) {
            binding.footerCenter.setOnLongClickListener {
                startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", packageName, null)
                })
                true
            }
        }

        binding.etUrls.apply {
            setAdapter(
                ArrayAdapter(
                    this@DashboardActivity,
                    android.R.layout.simple_list_item_1,
                    FRC.websites
                )
            )

            setText(
                mySharedPrefs!![PreferenceKeys.WEBSITE] ?: Firebase.remoteConfig.websites[0],
                false
            )

        }

        binding.buttonProceed.setOnClickListener {

            SELECTED_WEBSITE = binding.etUrls.text.toString()

            myApp.event("Proceed Clicked", mapOf("etUrl" to SELECTED_WEBSITE))

            if (SELECTED_WEBSITE !in Firebase.remoteConfig.websites) {
                showSToast("Website not supported")
                return@setOnClickListener
            }

            openWebview()
        }


        binding.tvUser.text = "Welcome, ${currentUser!!.id}"

        binding.tvMode.text = if (isPilot) "Admin" else "Child"


        binding.buttonLogout.setOnClickListener {
            myApp.event("Logout Clicked")
            requestLogout("Logout Clicked")
        }

        binding.checkForUpdateBtn.setOnClickListener {
            startActivity(Intent(this, UpdateActivity::class.java))
        }

    }

    override fun onResume() {
        super.onResume()

        verifySession()
    }

    private fun openWebview() {

        //proceed to Webview
        mySharedPrefs!!.applyString(PreferenceKeys.WEBSITE, SELECTED_WEBSITE)

        if (!SELECTED_WEBSITE.isWebsiteEnabled()) {
            showSToast("Website not enabled")
            return
        }


        if (currentUser?.room != DEV_ROOM) {
            if (SELECTED_WEBSITE.isWebsiteValidityExpired()) {
                showSToast("Website validity expired")
                return
            }
        }

        startActivity(Intent(this@DashboardActivity, WebviewActivity::class.java))

    }

    private fun requestLogout(reason: String) {

        myApp.logout(reason)

        startActivity(Intent(this@DashboardActivity, LoginActivity::class.java))
        finish()
    }

    private fun verifySession() {


        binding.inputLayout.visibility = View.INVISIBLE
        binding.loaderContainer.visibility = View.VISIBLE

        lifecycleScope.launch {
            runCatching {

                require(Firebase.remoteConfig.isEnabled)

                require(
                    api(Firebase.remoteConfig.apiUrl + "/config?token=" + mySharedPrefs!![PreferenceKeys.LOGIN_TOKEN])!!.int(
                        "status"
                    ) == 200
                )


                binding.inputLayout.visibility = View.VISIBLE
                binding.loaderContainer.visibility = View.INVISIBLE

                myApp.event(
                    "Verify Session",
                    mapOf(
                        "status" to true,
                        "isDeveloperOptionsEnabled" to myApp.isDeveloperOptionsEnabled
                    )
                )


                println("verifySession : valid")


            }.onFailure {

                println("verifySession : invalid")

                myApp.event(
                    "Verify Session",
                    mapOf(
                        "status" to false,
                        "isDeveloperOptionsEnabled" to myApp.isDeveloperOptionsEnabled
                    )
                )

                requestLogout("Session Verification Failed")
            }

        }
    }
}
