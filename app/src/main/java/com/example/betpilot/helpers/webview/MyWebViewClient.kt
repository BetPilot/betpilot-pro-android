package com.example.betpilot.helpers.webview

import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.betpilot.BuildConfig
import com.example.betpilot.helpers.*
import com.example.betpilot.helpers.Javascript.testJS
import com.example.betpilot.helpers.helpers.ld
import java.io.ByteArrayInputStream


class MyWebViewClient(
    private val input: Input,
    private val webViewViewModel: TracerViewModel?,
) : WebViewClient() {

    init {
        MLog.d(TAG, "input received: $input")
    }

    companion object {
        private const val TAG = "MyWebViewClient"
    }

    override fun onLoadResource(view: WebView?, url: String?) {
        MLog.d(TAG, "onLoadResource() called with: view = $view, url = $url")
        super.onLoadResource(view, url)
    }

    override fun onPageFinished(view: WebView?, url: String?) {
        MLog.d(TAG, "onPageFinished: called")
//        webViewViewModel?.addLogs("Loaded URL: $url")
//        view?.apply {
//            injectJsFromUrl(ValuesObj.SocketScript.ID, ValuesObj.SocketScript.URL)
//            val jsStrings = listOf(
//                "var bookmarkStake = ${input.bookMarkStake}; window.bookmarkStake = bookmarkStake;",
//                "var fancyStake = ${input.fancyStake}; window.fancyStake = fancyStake;",
//                "var isAdmin = ${input.isAdmin}; window.isAdmin = isAdmin;",
//                "var token = \"${input.token}\"; window.token = token;",
//                "var socketUser = \"${input.socketUser}\"; window.socketUser = socketUser;",
//                "var roomName = \"${input.room}\"; window.roomName = roomName;",
//                "var allowedsites = \"${input.allowedSites}\"; window.allowedsites = allowedsites;"
//            )
//            val jsStringData = jsStrings.joinToString(separator = " ")
//
//            val url1 = "${ValuesObj.FIREBASE_BASE_URL}/${input.scriptEndpoint}"
//            Log.e(TAG, "onPageFinished: scriptUrl: $url1")
//
//
//            injectJsFromUrl(
//                ValuesObj.BookScript.ID,
//                "",
//                jsStringData
//            )
//            injectJsFromAsset("script.js")
//        }

        view?.apply {
            runJS(testJS)
//            runJS(AllPaanel.enterCreds(input.siteUsername, input.sitePassword))

            val isPassenger = getRole() == "passenger"
            val enableSelfPilot = false
            val pilot = if (enableSelfPilot) getUserName() else getPilot()

            val vars = """
                
                window.ENABLE_BET_PILOT_INJECT = true;
                
                window.ENABLE_LOGS = '${BuildConfig.DEBUG}';
                window.OWN_ID = '${getUserName()}';
                
                window.IS_PASSENGER = ${isPassenger};
                window.OUR_PILOT = '${pilot}';
                
                window.bookmarkStake = ${getBookmarkStake()};
                window.fancyStake = ${getFancyStake()};
            """.trimIndent()

            val url1 = if (devMode)
                "https://betpilot-79205.web.app/uatbetpilot.js"
            else
                "https://betpilot-79205.web.app/betpilot.js"
            injectJsFromUrl(
                id = "betpilot",
                url = url1,
                jsStrings = vars
            )
        }


    }

    override fun shouldInterceptRequest(
        webView: WebView?,
        webResourceRequest: WebResourceRequest,
    ): WebResourceResponse? {
//        MLog.d(TAG, "shouldInterceptRequest(): request = $webResourceRequest")
        MLog.d(TAG, "shouldInterceptRequest(): request = ${webResourceRequest.url}")

//        val blockedUrls: List<String> = emptyList()
        val blockedUrls: List<String> = listOf("app.js")

        val finalBlockingUrls = blockedUrls.plus(input.ignorePatterns)

        webResourceRequest.url.toString().let { url ->
            finalBlockingUrls.find { url.contains(it, true) }?.let {
                return WebResourceResponse(
                    "text/javascript",
                    "UTF-8",
                    ByteArrayInputStream("console.log('Blocking $url');".toByteArray())
                )
            }
        }
        return super.shouldInterceptRequest(webView, webResourceRequest)
    }
}

fun WebView.myWebViewClient(
    input: Input,
    webViewViewModel: TracerViewModel? = null,
) {
    webViewClient = MyWebViewClient(input, webViewViewModel)
}

data class Input(
    val url: String,
    val bookMarkStake: String,
    val fancyStake: String,
    val isAdmin: Boolean,
    val token: String,
    val socketUser: String,
    val room: String,
    val scriptEndpoint: String,
    val allowedSites: List<String>,
    val ignorePatterns: List<String>,
    val siteUsername: String,
    val sitePassword: String,
) {
    init {
        ld("NEW INSTANCE: ${toString()}")
    }
}