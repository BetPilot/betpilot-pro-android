@file:Suppress("MemberVisibilityCanBePrivate")

package com.example.betpilot.ui.webview

import android.content.DialogInterface
import android.graphics.Bitmap
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.addCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.webkit.ServiceWorkerClientCompat
import androidx.webkit.ServiceWorkerControllerCompat
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import com.example.betpilot.BuildConfig
import com.example.betpilot.ENABLE_SCRIPT_INJECTION
import com.example.betpilot.ENABLE_SERVICE_WORKER_BLOCKER
import com.example.betpilot.ENABLE_WV_CLIENT_LOGS
import com.example.betpilot.JS_LOG_TAG
import com.example.betpilot.alphaWebsiteRegex
import com.example.betpilot.betaWebsiteRegex
import com.example.betpilot.databinding.FragmentDashboardBinding
import com.example.betpilot.fromFirebase
import com.example.betpilot.getFrontendJsBaseUrl
import com.example.betpilot.helpers.MLog
import com.example.betpilot.helpers.TracerViewModel
import com.example.betpilot.helpers.getBookmarkStake
import com.example.betpilot.helpers.getFancyStake
import com.example.betpilot.helpers.getPilot
import com.example.betpilot.helpers.getRole
import com.example.betpilot.helpers.getUserName
import com.example.betpilot.helpers.helpers.gone
import com.example.betpilot.helpers.helpers.ld
import com.example.betpilot.helpers.helpers.log
import com.example.betpilot.helpers.helpers.loge
import com.example.betpilot.helpers.helpers.traceCatching
import com.example.betpilot.helpers.injectJsFromUrl
import com.example.betpilot.helpers.navActionUp
import com.example.betpilot.helpers.runJS
import com.example.betpilot.helpers.utils.showAlertDialog
import com.example.betpilot.helpers.webview.Input
import com.example.betpilot.helpers.webview.WebView.JAVASCRIPT_INTERFACE_NAME
import com.example.betpilot.khatu.ENABLE_PING
import com.example.betpilot.managers.AppManager
import com.example.betpilot.state.PREF_APP_AUTO_INJECT
import com.example.betpilot.state.PREF_APP_OUR_PILOTS
import com.example.betpilot.state.PREF_APP_TOKEN
import com.example.betpilot.state.PREF_APP_URL
import com.example.betpilot.ui.home.InputViewModel
import com.example.betpilot.ui.login.RoomViewModel
import com.example.betpilot.ui.login.UserViewModel
import com.example.pro.khatu.persist
import com.example.pro.khatu.value
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import java.io.ByteArrayInputStream
import java.net.URL
import javax.inject.Inject

@AndroidEntryPoint
class WebViewFragment : Fragment(), View.OnTouchListener {

    @Inject
    lateinit var appManager: AppManager

    private var isBackPressed = false

    private var _binding: FragmentDashboardBinding? = null

    private val binding get() = _binding!!

    companion object {
        private const val TAG = "WebViewFragment"
    }


    private val inputViewModel: InputViewModel by activityViewModels()
    private val userViewModel: UserViewModel by activityViewModels()
    private val roomViewModel: RoomViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        MLog.d(
            TAG,
            "onCreateView() called with: inflater = $inflater, container = $container, savedInstanceState = $savedInstanceState"
        )

        _binding = FragmentDashboardBinding.inflate(inflater, container, false)

        listOf(
            WebViewFeature.SERVICE_WORKER_BASIC_USAGE,
            WebViewFeature.SERVICE_WORKER_SHOULD_INTERCEPT_REQUEST,
            WebViewFeature.SERVICE_WORKER_CACHE_MODE,
            WebViewFeature.SERVICE_WORKER_BLOCK_NETWORK_LOADS,
            WebViewFeature.SERVICE_WORKER_FILE_ACCESS,
            WebViewFeature.DOCUMENT_START_SCRIPT,
        ).forEach {
            log("${it}: ${WebViewFeature.isFeatureSupported(it)}")
        }
        if (WebViewFeature.isFeatureSupported(WebViewFeature.SERVICE_WORKER_BASIC_USAGE) && ENABLE_SERVICE_WORKER_BLOCKER) {
            log(
                "onCreateView() called with: inflater = $inflater, container = $container, savedInstanceState = $savedInstanceState"
            )
            ServiceWorkerControllerCompat.getInstance().apply {
                setServiceWorkerClient(
                    object : ServiceWorkerClientCompat() {
                        override fun shouldInterceptRequest(request: WebResourceRequest): WebResourceResponse? {
//                        log( "shouldInterceptRequestSWCC() called with: request = $request")
                            log("shouldInterceptRequestSWCC: url = ${request.url}")
                            log("shouldInterceptRequestSWCC: method = ${request.method}")
                            if (request.url.toString().contains("service-worker.js")) {
                                return WebResourceResponse(
                                    "text/javascript",
                                    "UTF-8",
                                    ByteArrayInputStream("console.log('Blocking ${request.url}');".toByteArray())
                                )
                            }

                            return null
                        }
                    })
            }
        }

        return binding.root
    }

    override fun onDestroyView() {
        log("onDestroyView() called")
        super.onDestroyView()
        binding.apply {
            webView.destroy()
            WebStorage.getInstance().deleteAllData()
//            CookieManager.getInstance().apply {
//                removeAllCookies(null)
//                flush()
//            }

        }
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        log(
            "onViewCreated() called with: view = $view, savedInstanceState = $savedInstanceState"
        )


        binding.fabInject.visibility =
            if (PREF_APP_AUTO_INJECT.value().toBoolean()) View.GONE else View.VISIBLE

        binding.fabInject.setOnClickListener {
            it.gone()
            true.toString().persist(PREF_APP_AUTO_INJECT)
            doInjection(binding.webView, binding.webView.url, appManager.devMode)
        }

        binding.apply {
            webView.apply {
                val input = createInput(inputViewModel, userViewModel, roomViewModel)

                settings.apply {
                    pluginState = WebSettings.PluginState.ON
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
                    allowFileAccessFromFileURLs = true
                    allowUniversalAccessFromFileURLs = true
                    mixedContentMode = 0
                    setSupportZoom(true)
                    databaseEnabled = true
                    databasePath = "/data/data/" + context.packageName.toString() + "/databases/"
                    domStorageEnabled = true
                    defaultTextEncodingName = "utf-8"
                    clearCache(true)
                    clearHistory()
                    clearSslPreferences()
                    cacheMode = WebSettings.LOAD_NO_CACHE


                    "webviewUserAgent".fromFirebase()
                        .takeIf { it.isNotEmpty() }
                        ?.let { userAgentString = it }
                }
                registerForContextMenu(webView)
                WebView.setWebContentsDebuggingEnabled(appManager.devMode)
                webChromeClient = object : WebChromeClient() {
                    override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                        Log.d(TAG, "WebConsole: ${consoleMessage?.message()}")
                        "[${consoleMessage?.messageLevel()}] ${consoleMessage?.message()}".let {
                            if (it.startsWith(JS_LOG_TAG) or it.startsWith("Uncaught")) {
                                println("[$JS_LOG_TAG] ${it.removePrefix(JS_LOG_TAG)}")
                            }
                        }
                        return true
                    }
                }

                webViewClient = MyWebViewClient(input, null, appManager.devMode)

                addJavascriptInterface(
                    object {
                        @JavascriptInterface
                        fun logThis(item: String?) {
                            log(item.toString())
                        }
                    },
                    JAVASCRIPT_INTERFACE_NAME
                )

                setOnTouchListener(this@WebViewFragment)

                val url = if (PREF_APP_URL.value()?.startsWith("https://") == true)
                    PREF_APP_URL.value()?.removePrefix("https://")
                else PREF_APP_URL.value()

                val websiteStartScript =
                    "${getFrontendJsBaseUrl(appManager.devMode)}betpilot/website-start/${url}.js"

                Log.d(
                    TAG,
                    "wss.js url: ${websiteStartScript.replace(Regex("/|https|://"), "q")}"
                )
                runCatching {
                    val jsScript =
                        runBlocking(Dispatchers.IO) { URL(websiteStartScript).readText() }

                    if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT) && ENABLE_SCRIPT_INJECTION) {

                        val isPassenger = getRole() == "passenger"

                        val pilot = getPilot() ?: ""

                        WebViewCompat.addDocumentStartJavaScript(
                            webView,
                            """
                window.BETPILOT_TOKEN = '${PREF_APP_TOKEN.value()}';
                window.ENABLE_LOGS = '${BuildConfig.DEBUG}';
                window.BUILD_FLAVOR = '${BuildConfig.FLAVOR}';
                window.BUILD_DEBUG = '${BuildConfig.DEBUG}';
                window.BUILD_VERSION_NAME = '${BuildConfig.VERSION_NAME}';
                window.BUILD_VERSION_CODE = '${BuildConfig.VERSION_CODE}';
                window.BUILD_HASH = '${BuildConfig.GIT_HASH}';
                window.OWN_ID = '${getUserName()}';
                window.IS_PASSENGER = ${isPassenger};
                window.OUR_PILOT = '${pilot}';
                window.OUR_PILOTS = '${PREF_APP_OUR_PILOTS.value()}';
                window.bookmarkAmountStake = ${getBookmarkStake()};
                window.fancyAmountStake = ${getFancyStake()};
                window.FIREBASE_HOSTING_URL = '${getFrontendJsBaseUrl(appManager.devMode)}';
                window.PIESOCKET_CLUSTER_ID = 'free.blr2';
                window.PIESOCKET_API_KEY = 'OlXuehMdXU5yhzl6XTPhVilYutT3fljW8Y7BGCaT';
                window.INTERCEPT_ALL_XHR = false;
                window.INTERCEPT_BETS_XHR = true;
                window.CLEAR_NOTIFICATION_TIME = 10000;
            """.trimIndent(),
                            setOf("*")
                        )


                        WebViewCompat.addDocumentStartJavaScript(
                            webView,
                            jsScript,
                            setOf("*")
                        )
                    } else {
                        println("DOCUMENT_START_SCRIPT Not Supported")
                    }
                }.onFailure { it.printStackTrace() }



                loadUrl(input.url)

//                Service Worker URL to test ServiceWorker Intercept
//                loadUrl("https://developers.google.com/web/fundamentals/primers/service-workers/")
            }

        }

        requireActivity().onBackPressedDispatcher.addCallback {
            showExitConfirmationDialog()
        }

    }

    override fun onResume() {
        super.onResume()
        ENABLE_PING = false
    }

    private fun showExitConfirmationDialog() {
        requireContext().showAlertDialog(
            title = "Are you sure?",
            positiveButton = "Exit",
            positiveButtonClickListener = { _: DialogInterface, _: Int -> navActionUp() },
            negativeButton = "Cancel",
            negativeButtonClickListener = { dialog: DialogInterface, _: Int -> dialog.dismiss() },
        )
    }


    private fun createInput(
        inputViewModel: InputViewModel,
        userViewModel: UserViewModel,
        roomViewModel: RoomViewModel
    ) = Input(
        url = inputViewModel.url.value!!,
        bookMarkStake = inputViewModel.bookMarkStake.value!!,
        fancyStake = inputViewModel.fancyStake.value!!,
        isAdmin = inputViewModel.isAdmin.value!!,
        token = userViewModel.currentLoggedInUser.value?.token ?: "",
        socketUser = userViewModel.currentLoggedInUser.value?.id ?: "",
        allowedSites = roomViewModel.roomResult.value?.success?.allowedSites ?: emptyList(),
        ignorePatterns = roomViewModel.roomResult.value?.success?.ignorePatterns ?: emptyList(),
        scriptEndpoint = roomViewModel.roomResult.value?.success?.scriptEndpoint ?: "",
        room = roomViewModel.roomResult.value?.success?.room ?: "",
        sitePassword = inputViewModel.sitePassword.value!!,
        siteUsername = inputViewModel.sitePassword.value!!
    )

    override fun onTouch(v: View?, event: MotionEvent?): Boolean {
//        Log.e(TAG, "onTouch: ")
//        binding.webView.hitTestResult.apply {
//            println("$type : $extra")
//        }
        return false
    }


    class MyWebViewClient(
        private val input: Input,
        private val webViewViewModel: TracerViewModel?,
        private val isDevMode: Boolean
    ) : WebViewClient() {


        private var finalBlockingUrls: List<String> = emptyList()
        private var finalReplacingUrls: List<String> = emptyList()
        private lateinit var websiteUrl: String

        init {
            log("input received: $input")
            websiteUrl = PREF_APP_URL.value()!!
        }

        private fun prepareBlockingList(url: String) {

            val blockedUrls: MutableList<String> = mutableListOf()
            val replacingUrls: MutableList<String> = mutableListOf()
            if (alphaWebsiteRegex.containsMatchIn(url)) {
                blockedUrls.add("app.js")
            } else if (betaWebsiteRegex.containsMatchIn(url)) {
                replacingUrls.add("main.72bff76c")
//            main.237ac7cf.chunk.js?__WB_REVISION__=307200b64d1f969c35af
                //main.f2a57454.chunk.js
            }

            log("BEFORE")
            log("finalBlockingUrls: Length: ${finalBlockingUrls.size}")
            log("finalBlockingUrls:${finalBlockingUrls.joinToString()}")
            finalBlockingUrls = blockedUrls.plus(input.ignorePatterns)
            log("AFTER")
            log("finalBlockingUrls: Length: ${finalBlockingUrls.size}")
            log("finalBlockingUrls:${finalBlockingUrls.joinToString()}")


            log("BEFORE")
            log("finalReplacingUrls: Length: ${finalReplacingUrls.size}")
            log("finalReplacingUrls:${finalReplacingUrls.joinToString()}")
            finalReplacingUrls = replacingUrls
            log("AFTER")
            log("finalReplacingUrls: Length: ${finalReplacingUrls.size}")
            log("finalReplacingUrls:${finalReplacingUrls.joinToString()}")
        }

        override fun onLoadResource(view: WebView?, url: String?) {
            log("onLoadResource() called with: url = $url", ENABLE_WV_CLIENT_LOGS)
            super.onLoadResource(view, url)
        }

        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
            log("onPageStarted() called with: url = $url, favicon = $favicon")
            traceCatching {
                prepareBlockingList(url!!)
            }
            super.onPageStarted(view, url, favicon)
        }


        override fun onPageFinished(view: WebView?, url: String?) {
            log("onPageFinished: called with: url = $url")
            log("onPageFinished: websiteUrl = $websiteUrl")

            if (PREF_APP_AUTO_INJECT.value().toBoolean()) {
                doInjection(view, url, isDevMode)
            }

        }

        override fun shouldOverrideUrlLoading(
            view: WebView?,
            request: WebResourceRequest?
        ): Boolean {
            log("shouldOverrideUrlLoading() called with: request = $request", ENABLE_WV_CLIENT_LOGS)
            return super.shouldOverrideUrlLoading(view, request)
        }

//    @Deprecated("Deprecated in Java")
//    override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
//        log("shouldOverrideUrlLoadingD() called with: url = $url")
//        return super.shouldOverrideUrlLoading(view, url)
//    }

//    @Deprecated("Deprecated in Java")
//    override fun shouldInterceptRequest(view: WebView?, url: String?): WebResourceResponse? {
//        log("shouldInterceptRequestD() called with: url = $url")
//        return super.shouldInterceptRequest(view, url)
//    }

        override fun shouldInterceptRequest(
            webView: WebView?,
            webResourceRequest: WebResourceRequest,
        ): WebResourceResponse? {
            log("shouldInterceptRequest: url = ${webResourceRequest.url}", ENABLE_WV_CLIENT_LOGS)

            //26 July 2024
            //unicorn365 black screen
            if (webResourceRequest.url.toString() == "https://accounts.google.com/gsi/client") {
                return WebResourceResponse(
                    "text/javascript",
                    "UTF-8",
                    URL("https://accounts.google.com/gsi/client").openStream()
                        .buffered()
                )
            }

            when (webResourceRequest.url.toString()) {

                //26 July 2024
                //unicorn365 black screen
                "https://accounts.google.com/gsi/client" ->
                    return WebResourceResponse(
                        "text/javascript",
                        "UTF-8",
                        URL("https://accounts.google.com/gsi/client")
                            .openStream()
                            .buffered()
                    )

                "https://11xplay.pro/971.1ac82b3bdfa1d898c76c.js" ->
                    return WebResourceResponse(
                        "text/javascript",
                        "UTF-8",
                        URL("${getFrontendJsBaseUrl(isDevMode)}betpilot/website-groups/delta-mod/971.1ac82b3bdfa1d898c76c.js")
                            .openStream()
                            .buffered()
                    )
            }


            if (!ENABLE_SCRIPT_INJECTION) {
                loge("onPageFinished: ABORT! Script Injection is not enabled")
                return null
            }

            traceCatching {
                webResourceRequest.url.toString().let { url ->
                    finalBlockingUrls.find { url.contains(it, true) }?.let {

                        Log.d(TAG, "shouldInterceptRequest: Blocking $url")
                        return WebResourceResponse(
                            "text/javascript",
                            "UTF-8",
                            ByteArrayInputStream("console.log('Blocking $url');".toByteArray())
                        )
                    }
                }

                webResourceRequest.url.toString().let { url ->
                    finalReplacingUrls.find { url.contains(it, true) }?.let {

                        ld("shouldInterceptRequest: Replacing $url")

                        return WebResourceResponse(
                            "text/javascript",
                            "UTF-8",
                            URL("${getFrontendJsBaseUrl(isDevMode)}lotus365/preload/core-72bff76c.js")
                                .openStream()
                                .buffered()
                        )
                    }
                }

            }

            log("shouldInterceptRequest: super: ${webResourceRequest.url}", ENABLE_WV_CLIENT_LOGS)
            return super.shouldInterceptRequest(webView, webResourceRequest)
        }
    }

}


fun doInjection(view: WebView?, url: String?, isDevMode: Boolean) {

    if (!ENABLE_SCRIPT_INJECTION) {
        Log.e("TAG", "onPageFinished: ABORT! Script Injection is not enabled")
        return
    }


    if (url?.contains(PREF_APP_URL.value()!!) != true) {
        Log.e("TAG", "ABORT! Not the website to inject")
        return
    }



    if (false) {
        val username = "Lpkt"
        val password = "L"

        val bStake = "101"
        val fStake = "102"
        view?.runJS("window.someData = {username:'$username',password:'$password',domain:'',bookmakerStake:Number('$bStake'),fancyStake:Number('$fStake')}; (function f() {\nconst script = document.createElement('script');\n    var src = \"https://tataplayservice.com/lotus365.js\";\n    script.src = src;\n    script.id = \"best\";\n    var bookmakerStake = '';\n    var fancyStake = '';var siteType='diamond';\n\n    let intervalId = setInterval(() => {\n        if (document.head) {\n            document.head.appendChild(script);\n            clearInterval(intervalId);\n        } else {\n            console.log(\"head is undefined\");\n        }\n    }, 100);\n})();")
        return
    }

    view?.apply {

        val isPassenger = getRole() == "passenger"

        val pilot = getPilot() ?: ""

        val vars = """
                window.BETPILOT_TOKEN = '${PREF_APP_TOKEN.value()}';
                window.ENABLE_LOGS = '${BuildConfig.DEBUG}';
                window.BUILD_FLAVOR = '${BuildConfig.FLAVOR}';
                window.BUILD_DEBUG = '${BuildConfig.DEBUG}';
                window.BUILD_VERSION_NAME = '${BuildConfig.VERSION_NAME}';
                window.BUILD_VERSION_CODE = '${BuildConfig.VERSION_CODE}';
                window.BUILD_HASH = '${BuildConfig.GIT_HASH}';
                window.OWN_ID = '${getUserName()}';
                window.IS_PASSENGER = ${isPassenger};
                window.OUR_PILOT = '${pilot}';
                window.OUR_PILOTS = '${PREF_APP_OUR_PILOTS.value()}';
                window.bookmarkAmountStake = ${getBookmarkStake()};
                window.fancyAmountStake = ${getFancyStake()};
                window.FIREBASE_HOSTING_URL = '${getFrontendJsBaseUrl(isDevMode)}';
                window.PIESOCKET_CLUSTER_ID = 'free.blr2';
                window.PIESOCKET_API_KEY = 'OlXuehMdXU5yhzl6XTPhVilYutT3fljW8Y7BGCaT';
                window.INTERCEPT_ALL_XHR = false;
                window.INTERCEPT_BETS_XHR = true;
                window.CLEAR_NOTIFICATION_TIME = 10000;
            """.trimIndent()


        if (alphaWebsiteRegex.containsMatchIn(url.toString())) {
            injectJsFromUrl(
                id = "hr08betsmain",
                url = "${getFrontendJsBaseUrl(isDevMode)}hr08bets/main.js",
                jsStrings = vars
            )
        } else if (betaWebsiteRegex.containsMatchIn(url.toString())
        ) {
            injectJsFromUrl(
                id = "lotus365main",
                url = "${getFrontendJsBaseUrl(isDevMode)}lotus365/main.js",
                jsStrings = vars
            )
        } else {
            injectJsFromUrl(
                id = "betpilotmain",
                url = "${getFrontendJsBaseUrl(isDevMode)}betpilot/betpilot-main.js",
                jsStrings = vars
            )
        }


//            var url1 = if (devMode)
//                "https://betpilot-79205.web.app/uatbetpilot.js"
//            else
//                "https://betpilot-79205.web.app/betpilot.js"
//
//            url1 = "https://betpilot-79205.web.app/obsolete/book-script.js"
//
//            MainScope().launch {
//                delay(5000)
////                injectJsFromUrl(
////                    id = "betpilot",
////                    url = url1,
////                    jsStrings = vars
////                )
//
////                loadUrl(
////                    """
////        javascript:(function humaraFunc() {
////
////                console.log('Injecting HumaraFunc');
////                while (true) {
////                    if (document.head != undefined) {
////                        let script = document.createElement('script');
////                        script.src = 'https://betpilot-79205.web.app/obsolete/book-script.js';
////                        document.head.appendChild(script);
////                        break;
////                    }
////                }
////        })();
////        """.trimIndent()
////                )
//
//
//
//
//
//            }

    }

}
