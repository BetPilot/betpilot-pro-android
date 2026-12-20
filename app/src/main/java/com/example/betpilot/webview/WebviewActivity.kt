@file:Suppress("SetTextI18n", "SetJavaScriptEnabled")

package com.example.betpilot.webview

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings.LOAD_CACHE_ELSE_NETWORK
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import arrow.core.rightIfNull
import com.example.betpilot.BuildConfig
import com.example.betpilot.BuildConfig.GIT_HASH
import com.example.betpilot.BuildConfig.VERSION_NAME
import com.example.betpilot.PreferenceKeys
import com.example.betpilot.PreferenceKeys.LOGIN_TOKEN
import com.example.betpilot.TAG
import com.example.betpilot.api
import com.example.betpilot.apiUrl
import com.example.betpilot.currentUser
import com.example.betpilot.databinding.ActivityWebviewBinding
import com.example.betpilot.frontendJsBaseUrl
import com.example.betpilot.get
import com.example.betpilot.helpers.helpers.log
import com.example.betpilot.helpers.helpers.showSToast
import com.example.betpilot.helpers.originOnly
import com.example.betpilot.helpers.sanitizedDomain
import com.example.betpilot.helpers.showLToast
import com.example.betpilot.isEnabled
import com.example.betpilot.login.DomainConfig
import com.example.betpilot.login.LoginActivity
import com.example.betpilot.login.username
import com.example.betpilot.myApp
import com.example.betpilot.mySharedPrefs
import com.example.betpilot.somethingIsWrong
import com.example.betpilot.utils.clearAll
import com.example.betpilot.utils.get
import com.example.betpilot.utils.int
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.ktx.remoteConfig
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.URL


class WebviewActivity : AppCompatActivity() {


    private lateinit var binding: ActivityWebviewBinding

    private lateinit var currentWebsite: String
    private lateinit var currentWSS: String
    private lateinit var currentWSSPath: String

    private lateinit var betpilotVars: String

    private lateinit var domainConfigs: Map<String, DomainConfig>

    private lateinit var currentDomainConfig: DomainConfig

    private var scriptInjected = false

    private fun injectScript() {
        if (scriptInjected) {
            showSToast("Script already injected")
            return
        }
        val id = "wss"
        showSToast("Injecting Script...")

        val jsCode = """
            (function() {
                if (window.__BETPILOT_INJECTED__ || document.getElementById('$id')) {
                    console.log('BetPilot script already injected, skipping');
                    return;
                }
                window.__BETPILOT_INJECTED__ = true;
                console.log('Injecting Script from URL');

                $betpilotVars

                const script = document.createElement('script');
                script.id = '$id';
                script.src = '$currentWSS';

                if (document.head) {
                    document.head.appendChild(script);
                } else {
                    let intervalId = setInterval(() => {
                        console.log('[BetPilot APP] Running Interval')
                        if (document.head) {
                            if (!document.getElementById('$id')) {
                                document.head.appendChild(script);
                            }
                            clearInterval(intervalId);
                        }
                    }, 100);
                }
            })();
        """.trimIndent()

        binding.webView.evaluateJavascript(jsCode, null)
        scriptInjected = true
        binding.btInjectScript.visibility = View.GONE
        showSToast("Script injected")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        binding = ActivityWebviewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        domainConfigs = Gson().fromJson(
            Firebase.remoteConfig["wss"],
            object : TypeToken<Map<String, DomainConfig>>() {}.type
        )


        currentWebsite = mySharedPrefs?.get(PreferenceKeys.WEBSITE)!!

        mySharedPrefs!![PreferenceKeys.WEBSITE]?.let {
            currentWebsite = it
        } ?: run{
            showLToast("Website URL not found")
            finish()
        }

        println("currentWebsite: $currentWebsite")


        domainConfigs[currentWebsite]?.let {
            currentDomainConfig = it
        } ?: run {
            showLToast("Website config missing")
            finish()
        }


        currentDomainConfig.minVersion?.let{
            if (it > BuildConfig.VERSION_CODE) {
                showLToast("Please update to at least $VERSION_NAME")
                finish()
            }
        } ?: run {
            showLToast("Website minVersion missing")
            finish()
        }



        currentWSSPath =
            currentDomainConfig.wssPath
                ?: "/betpilot/v2/wss/${currentWebsite.originOnly()}.js"


        currentWSS = "${Firebase.remoteConfig.frontendJsBaseUrl}${currentWSSPath}"
        println("currentWSS: $currentWSS")


        betpilotVars = """
                    window.USER_BUNDLE = ${mySharedPrefs!![PreferenceKeys.LOGIN_RESPONSE]};
                    
                    window.ANDROID_BUNDLE = {
                        "currentWebsite": '$currentWebsite',
                        "currentWSS": '$currentWSS',
                        "piesocketClusterId": '${Firebase.remoteConfig["piesocketClusterId"]}',
                        "piesocketApiKey": '${Firebase.remoteConfig["piesocketApiKey"]}',
                        'frontendJsBaseUrl': '${Firebase.remoteConfig.frontendJsBaseUrl}',
                        'mixpanelToken': '${BuildConfig.MIXPANEL_TOKEN}'
                    };
            """.trimIndent()

        binding.footerRight.text = "$VERSION_NAME ($GIT_HASH)"

        binding.headerCenter.text = currentWebsite

        when (currentUser?.role) {
            "pilot" ->
                binding.headerLeft.text = "${currentUser!!.username} (A)"

            "passenger" ->
                binding.headerLeft.text = "${currentUser!!.username} (C)"
        }

        binding.headerRight.text = currentUser?.room

        val isAutoInject = currentDomainConfig.autoInject ?: true

        if (!isAutoInject) {
            binding.btInjectScript.visibility = View.VISIBLE
            binding.btInjectScript.setOnClickListener {
                injectScript()
            }
        }

        binding.btCloseWebview.setOnClickListener {
            myApp.event(
                "Close Webview Clicked", mapOf(
                    "webviewUrl" to binding.webView.url
                )
            )
            finish()
        }

        binding.btRefreshWebview.setOnClickListener {
            myApp.event(
                "Refresh Webview Clicked", mapOf(
                    "webviewUrl" to binding.webView.url
                )
            )

            binding.webView.clearCache(true)
            scriptInjected = false
            if (!isAutoInject) {
                binding.btInjectScript.visibility = View.VISIBLE
            }
            binding.webView.reload()
        }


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
            cacheMode = LOAD_CACHE_ELSE_NETWORK
        }



        registerForContextMenu(binding.webView)
        WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG)

        binding.webView.webChromeClient = object : WebChromeClient() {
            override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean = true
        }

        val wssObject =
            Json.parseToJsonElement(Firebase.remoteConfig["wss"]).jsonObject[currentWebsite]

        val urlIntercepts = wssObject
            ?.jsonObject?.get("urlIntercepts")
            ?.jsonObject?.mapValues { it.value.jsonPrimitive.content }

        val docIntercepts = wssObject
            ?.jsonObject?.get("docIntercepts")
            ?.jsonObject?.mapValues { it.value.jsonPrimitive.content }

        val injectUrls: List<String> = wssObject?.jsonObject?.get("injectUrls")?.jsonArray?.map {
            it.jsonPrimitive.content
        } ?: emptyList()


        binding.webView.webViewClient = object : WebViewClient() {

            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {

                println("shouldInterceptRequest: url = ${request?.url}")

                urlIntercepts?.get(request?.url?.toString())?.let {
                    return WebResourceResponse(
                        "text/javascript",
                        "UTF-8",
                        URL("${Firebase.remoteConfig.frontendJsBaseUrl}/${it}").openStream()
                            .buffered()
                    )
                }


                if (request?.url?.toString()?.originOnly() == currentWebsite) {

                    docIntercepts?.let {
                        var html = URL(request.url?.toString()).readText()

                        docIntercepts.forEach {
                            html = html.replace(it.key, it.value)
                        }

                        return WebResourceResponse(
                            "text/html",
                            "UTF-8",
                            html.byteInputStream()
                        )
                    }

                }

                return super.shouldInterceptRequest(view, request)
            }


            override fun onPageFinished(view: WebView?, url: String?) {
                log("onPageFinished: called with: url = $url")
                log("onPageFinished: websiteUrl = $currentWebsite")

                if (!isAutoInject) {
                    return
                }

                if (!WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {

                    val id = "wss"

                    view?.loadUrl(
                        """
        javascript:(function h$id() {
        
                console.log('Injecting Script from URL');


                $betpilotVars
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

        if (isAutoInject && WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {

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

        binding.webView.loadUrl(currentWebsite.sanitizedDomain())


        onBackPressedDispatcher.addCallback {
            binding.btCloseWebview.visibility = View.VISIBLE
            binding.btRefreshWebview.visibility = View.VISIBLE

            lifecycleScope.launch {
                delay(1200L)
                binding.btCloseWebview.visibility = View.GONE
                binding.btRefreshWebview.visibility = View.GONE
            }
        }
    }


    override fun onResume() {
        super.onResume()

        checkSession()
    }

    override fun onDestroy() {

        binding.webView.run {
            (parent as? ViewGroup)?.removeView(this)
            removeAllViews()
            destroy()
        }

        super.onDestroy()

    }

    private fun checkSession() {

        lifecycleScope.launch {
            runCatching {

                require(Firebase.remoteConfig.isEnabled)

                require(
                    api(
                        "${Firebase.remoteConfig.apiUrl}/config?token=${
                            mySharedPrefs?.get(
                                LOGIN_TOKEN
                            )
                        }"
                    )!!.int("status") == 200
                )


            }.onFailure {
                showSToast("Session Expired")
                mySharedPrefs?.clearAll()
                startActivity(Intent(this@WebviewActivity, LoginActivity::class.java))
                finish()
            }

        }
    }
}