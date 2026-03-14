package com.example.betpilot.dashboard

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebStorage
import android.webkit.WebView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.betpilot.BuildConfig.GIT_HASH
import com.example.betpilot.BuildConfig.VERSION_NAME
import com.example.betpilot.FRC
import com.example.betpilot.PK
import com.example.betpilot.PreferenceKeys.LOGIN_TOKEN
import com.example.betpilot.UpdateActivity
import com.example.betpilot.api
import com.example.betpilot.apiUrl
import com.example.betpilot.currentUser
import com.example.betpilot.databinding.ActivityDashboardBinding
import com.example.betpilot.get
import com.example.betpilot.helpers.helpers.showSToast
import com.example.betpilot.helpers.originOnly
import com.example.betpilot.isDeveloperOptionsEnabled
import com.example.betpilot.isEnabled
import com.example.betpilot.isPilot
import com.example.betpilot.logEvent
import com.example.betpilot.myApp
import com.example.betpilot.mySP
import com.example.betpilot.ui.login.LoginActivity
import com.example.betpilot.utils.applyString
import com.example.betpilot.utils.clearAll
import com.example.betpilot.utils.get
import com.example.betpilot.utils.int
import com.example.betpilot.webview.WebviewActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject

class DashboardActivity : AppCompatActivity() {


    private lateinit var binding: ActivityDashboardBinding

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.footerRight.text = "$VERSION_NAME ($GIT_HASH)"

        binding.footerCenter.setOnLongClickListener {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
            })
            true
        }

        val websiteList: List<Map<String, Any?>> =
            Gson().fromJson(
                FRC["websites"],
                object : TypeToken<List<Map<String, Any?>>>() {}.type
            )

        val websiteUrlList =
            websiteList.mapNotNull { it["url"] as? String }.toTypedArray()


        val urlWithAutoInject: Map<String, Boolean?> = websiteList.associate {
            Pair(
                it["url"] as String,
                it["autoInject"] as? Boolean
            )
        }



        binding.etUrls.apply {

            setAdapter(
                ArrayAdapter(
                    this@DashboardActivity,
                    android.R.layout.simple_list_item_1,
                    websiteUrlList
                )
            )

            setText(websiteUrlList[0], false)


        }

        binding.buttonProceed.setOnClickListener {

            myApp.mAnalytics.logEvent(
                "Proceed Clicked",
                mapOf(
                    "etUrl" to binding.etUrls.text.toString(),
                )
            )


            val wss = Json.parseToJsonElement(FRC["wss"])
                .jsonObject[binding.etUrls.text.toString()]
                ?.jsonObject

            if (wss == null) {
                showSToast("Website not supported")
                return@setOnClickListener
            }

            //proceed to Webview
            mySP.applyString(
                PK.AUTO_INJECT,
                (urlWithAutoInject[it.toString()] ?: true).toString()
            )

            mySP.applyString(PK.WEBSITE, binding.etUrls.text.toString())


            startActivity(Intent(this@DashboardActivity, WebviewActivity::class.java))

        }


        binding.tvUser.text = "Welcome, ${currentUser["_id"]}"

        binding.tvMode.text = if (isPilot) "Admin" else "Child"


        binding.buttonLogout.setOnClickListener {
            myApp.mAnalytics.logEvent("Logout Clicked")
            requestLogout()
        }


        //set last used website
        mySP[PK.WEBSITE]?.let { binding.etUrls.setText(it.originOnly()) }

        binding.checkForUpdateBtn.setOnClickListener {
            startActivity(Intent(this, UpdateActivity::class.java))
        }

    }

    private fun requestLogout() {
        mySP.clearAll()

        CookieManager.getInstance().removeAllCookies(null)
        CookieManager.getInstance().flush()

        WebStorage.getInstance().deleteAllData()


        WebView(this@DashboardActivity).apply {
            clearCache(true)
            clearHistory()
            clearFormData()
            destroy()
        }

        myApp.mAnalytics.run {
            flush()
            reset()
        }


        myApp.mAnalytics.logEvent("Logout")

        startActivity(Intent(this@DashboardActivity, LoginActivity::class.java))
        finish()
    }

    override fun onResume() {
        super.onResume()

        verifySession()
    }

    private fun verifySession() {


        binding.inputLayout.visibility = View.INVISIBLE
        binding.loaderContainer.visibility = View.VISIBLE

        lifecycleScope.launch {
            runCatching {

                require(FRC.isEnabled)

                require(api(FRC.apiUrl + "/config?token=" + mySP[LOGIN_TOKEN])!!.int("status") == 200)


                binding.inputLayout.visibility = View.VISIBLE
                binding.loaderContainer.visibility = View.INVISIBLE

                myApp.mAnalytics.logEvent(
                    "Verify Session",
                    mapOf(
                        "status" to true,
                        "isDeveloperOptionsEnabled" to myApp.isDeveloperOptionsEnabled
                    )
                )


                println("verifySession : valid")


            }.onFailure {

                println("verifySession : invalid")

                myApp.mAnalytics.logEvent(
                    "Verify Session",
                    mapOf(
                        "status" to false,
                        "isDeveloperOptionsEnabled" to myApp.isDeveloperOptionsEnabled
                    )
                )

                requestLogout()
            }

        }
    }
}
