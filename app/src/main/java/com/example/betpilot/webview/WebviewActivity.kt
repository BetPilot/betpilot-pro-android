package com.example.betpilot.webview

import android.annotation.SuppressLint
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import com.example.betpilot.BuildConfig
import com.example.betpilot.ENABLE_SCRIPT_INJECTION
import com.example.betpilot.FRC
import com.example.betpilot.PK
import com.example.betpilot.PreferenceKeys.LOGIN_TOKEN
import com.example.betpilot.TAG
import com.example.betpilot.api
import com.example.betpilot.apiUrl
import com.example.betpilot.databinding.ActivityWebviewBinding
import com.example.betpilot.frontendJsBaseUrl
import com.example.betpilot.helpers.getBookmarkStake
import com.example.betpilot.helpers.getFancyStake
import com.example.betpilot.helpers.getRole
import com.example.betpilot.helpers.getUserName
import com.example.betpilot.helpers.helpers.gone
import com.example.betpilot.helpers.helpers.invisible
import com.example.betpilot.helpers.helpers.log
import com.example.betpilot.helpers.helpers.showSToast
import com.example.betpilot.helpers.helpers.visible
import com.example.betpilot.helpers.injectJsFromUrl
import com.example.betpilot.helpers.navActionUp
import com.example.betpilot.helpers.originOnly
import com.example.betpilot.helpers.utils.showAlertDialog
import com.example.betpilot.isEnabled
import com.example.betpilot.mySP
import com.example.betpilot.somethingIsWrong
import com.example.betpilot.state.PREF_APP_AUTO_INJECT
import com.example.betpilot.state.PREF_APP_OUR_PILOTS
import com.example.betpilot.state.PREF_APP_URL
import com.example.betpilot.ui.login.LoginActivity
import com.example.betpilot.ui.webview.doInjection
import com.example.betpilot.utils.clearAll
import com.example.betpilot.utils.get
import com.example.betpilot.utils.int
import com.example.pro.khatu.value
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.ktx.remoteConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.net.URL

class WebviewActivity : AppCompatActivity() {


    private lateinit var binding: ActivityWebviewBinding

    private lateinit var currentWebsite: String
    private lateinit var currentWSS: String

    private lateinit var betpilotVars: String

    @SuppressLint("SetTextI18n", "SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        binding = ActivityWebviewBinding.inflate(layoutInflater)
        setContentView(binding.root)


        currentWebsite = mySP[PK.WEBSITE]!!

        currentWSS =
            "${FRC.frontendJsBaseUrl}/betpilot/v2/wss/${currentWebsite.originOnly()}.js"

        println("currentWebsite: $currentWebsite")
        println("currentWSS: $currentWSS")


        betpilotVars = """
                    window.BetPilot = {

                        USER_BUNDLE : ${mySP[PK.LOGIN_RESPONSE]},
                        
                        ANDROID_BUNDLE: {
                            "currentWebsite": '$currentWebsite',
                            "currentWSS": '$currentWSS'
                        },

                        FIREBASE_BUNDLE : {
                            "piesocketClusterId": 'free.blr2',
                            "piesocketApiKey": 'OlXuehMdXU5yhzl6XTPhVilYutT3fljW8Y7BGCaT'
                    }
            """.trimIndent()

        binding.footerRight.text = BuildConfig.VERSION_NAME

        binding.windowLocation.text = currentWebsite

        binding.fabInject.setOnClickListener { finish() }


        binding.webView.settings.apply {
            javaScriptCanOpenWindowsAutomatically = true
            setSupportMultipleWindows(true)
            setSupportZoom(true)
            builtInZoomControls = true
            allowFileAccess = true
            displayZoomControls = false
            domStorageEnabled = true
            useWideViewPort = true
            loadWithOverviewMode = true
            javaScriptEnabled = true
            mixedContentMode = 0
            setSupportZoom(true)
            databaseEnabled = true
            domStorageEnabled = true
            defaultTextEncodingName = "utf-8"
        }



        registerForContextMenu(binding.webView)
        WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG)

        binding.webView.webChromeClient = object : WebChromeClient() {
            override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean = true
        }


        binding.webView.webViewClient = object : WebViewClient() {

            override fun onPageFinished(view: WebView?, url: String?) {
                log("onPageFinished: called with: url = $url")
                log("onPageFinished: websiteUrl = $currentWebsite")


                if (!WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {

                    val id = "wss"

                    view?.loadUrl(
                        """
        javascript:(function h$id() {
        
                console.log('Injecting Script from URL');

                const script = document.createElement('script');
                var src = "$currentWSS";
                script.src = src;
                script.id = "$id";
                let intervalId = setInterval(() => {
                    if (document.head && !document.getElementById("$id")) {
                        document.head.appendChild(script);
                        clearInterval(intervalId);
                    } else if (document.getElementById("$id")) {
                        clearInterval(intervalId);
                    } else {
                        console.log("head is undefined");
                    }
                }, 100);
            })();
        """
                    )
                }

            }
        }

        if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {

            Log.d(TAG, "onCreate: 13213 supported")

            WebViewCompat.addDocumentStartJavaScript(
                binding.webView,
                betpilotVars,
                setOf("*")
            )


            runCatching {
                WebViewCompat.addDocumentStartJavaScript(
                    binding.webView,
                    runBlocking { withContext(Dispatchers.IO) { URL(currentWSS).readText() } },
                    setOf("*")
                )
            }.onFailure {
                it.printStackTrace()
                somethingIsWrong(131232)
                finish()
            }

        }

        binding.webView.loadUrl(currentWebsite)


        onBackPressedDispatcher.addCallback {
            binding.fabInject.visible()

            lifecycleScope.launch {
                delay(3000L)
                binding.fabInject.gone()
            }
        }
    }


    override fun onResume() {
        super.onResume()

        checkSession()
    }


    private fun checkSession() {

        lifecycleScope.launch {
            runCatching {

                require(FRC.isEnabled)

                require(api(FRC.apiUrl + "/config?token=" + mySP[LOGIN_TOKEN])!!.int("status") == 200)


            }.onFailure {
                showSToast("Session Expired")
                mySP.clearAll()
                startActivity(Intent(this@WebviewActivity, LoginActivity::class.java))
                finish()
            }

        }
    }
}