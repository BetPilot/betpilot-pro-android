package com.example.betpilot.dashboard

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.webkit.CookieManager
import android.webkit.WebStorage
import android.webkit.WebView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import com.example.betpilot.FRC
import com.example.betpilot.PK
import com.example.betpilot.PreferenceKeys.LOGIN_TOKEN
import com.example.betpilot.api
import com.example.betpilot.apiUrl
import com.example.betpilot.currentUser
import com.example.betpilot.databinding.ActivityDashboardBinding
import com.example.betpilot.get
import com.example.betpilot.helpers.helpers.invisible
import com.example.betpilot.helpers.helpers.showSToast
import com.example.betpilot.helpers.helpers.visible
import com.example.betpilot.helpers.originOnly
import com.example.betpilot.helpers.toUrl
import com.example.betpilot.isEnabled
import com.example.betpilot.isPilot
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

class DashboardActivity : AppCompatActivity() {


    private lateinit var binding: ActivityDashboardBinding

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)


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

        binding.fab.setOnClickListener {

            //proceed to Webview
            mySP.applyString(
                PK.AUTO_INJECT,
                (urlWithAutoInject[it.toString()] ?: true).toString()
            )

            mySP.applyString(PK.WEBSITE, binding.etUrls.text.toString())

            startActivity(Intent(this@DashboardActivity, WebviewActivity::class.java))

        }


        binding.tvUser.text = "Welcome, ${currentUser["_id"]}"

        binding.tvMode.text = if (isPilot) "Pilot" else "Passenger"


        binding.fabLogout.setOnClickListener { logout() }


        //set last used website
        mySP[PK.WEBSITE]?.let { binding.etUrls.setText(it.originOnly()) }

    }

    private fun logout() {
        showSToast("Session Expired")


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



        startActivity(Intent(this@DashboardActivity, LoginActivity::class.java))
        finish()
    }

    override fun onResume() {
        super.onResume()

        checkSession()
    }

    private fun checkSession() {


        binding.inputLayout.invisible()
        binding.loaderContainer.visible()

        lifecycleScope.launch {
            runCatching {

                require(FRC.isEnabled)

                require(api(FRC.apiUrl + "/config?token=" + mySP[LOGIN_TOKEN])!!.int("status") == 200)


                binding.inputLayout.visible()
                binding.loaderContainer.invisible()


            }.onFailure {
                logout()
            }

        }
    }
}