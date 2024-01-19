package com.example.betpilot.ui.webview

import AllPaanel
import android.app.Instrumentation
import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebStorage
import android.webkit.WebView
import androidx.activity.addCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.test.uiautomator.UiDevice
import androidx.webkit.ServiceWorkerClientCompat
import androidx.webkit.ServiceWorkerControllerCompat
import androidx.webkit.WebViewFeature
import com.example.betpilot.BuildConfig
import com.example.betpilot.databinding.FragmentDashboardBinding
import com.example.betpilot.helpers.MLog
import com.example.betpilot.helpers.helpers.log
import com.example.betpilot.helpers.isDevMode
import com.example.betpilot.helpers.navActionUp
import com.example.betpilot.helpers.runJS
import com.example.betpilot.helpers.utils.showAlertDialog
import com.example.betpilot.helpers.webview.Input
import com.example.betpilot.helpers.webview.myJSInterface
import com.example.betpilot.helpers.webview.myWebChromeClient
import com.example.betpilot.helpers.webview.myWebSettings
import com.example.betpilot.helpers.webview.myWebViewClient
import com.example.betpilot.khatu.ENABLE_PING
import com.example.betpilot.ui.home.InputViewModel
import com.example.betpilot.ui.login.RoomViewModel
import com.example.betpilot.ui.login.UserViewModel
import java.io.ByteArrayInputStream


class WebViewFragment : Fragment(), View.OnTouchListener {
    private var isBackPressed = false

    private var _binding: FragmentDashboardBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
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
        ).forEach {
            log("${it}: ${WebViewFeature.isFeatureSupported(it)}")
        }
        if (WebViewFeature.isFeatureSupported(WebViewFeature.SERVICE_WORKER_BASIC_USAGE)) {
            log(
                "onCreateView() called with: inflater = $inflater, container = $container, savedInstanceState = $savedInstanceState"
            )
            ServiceWorkerControllerCompat.getInstance().apply {
                setServiceWorkerClient(
                    object : ServiceWorkerClientCompat() {
                        override fun shouldInterceptRequest(request: WebResourceRequest): WebResourceResponse? {
//                        log( "shouldInterceptRequestSWCC() called with: request = $request")
                            log("shouldInterceptRequestSWCC: url = ${request.url}")
                            if(request.url.toString().contains("service-worker.js")){
                                return WebResourceResponse(
                                    "text/javascript",
                                    "UTF-8",
                                    ByteArrayInputStream("console.log('Blocking ${request.url}');".toByteArray())
                                )
                            }

                            return null
                        }
                    })
//                serviceWorkerWebSettings.apply {
//                    allowContentAccess = true
//                    allowFileAccess = true
//                    blockNetworkLoads = true
//                }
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
            CookieManager.getInstance().apply {
                removeAllCookies(null)
                flush()
            }

        }
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        log(
            "onViewCreated() called with: view = $view, savedInstanceState = $savedInstanceState"
        )
        binding.apply {
            webView.apply {
                val input = createInput(inputViewModel, userViewModel, roomViewModel)
                myWebSettings()
                registerForContextMenu(webView)
                WebView.setWebContentsDebuggingEnabled(isDevMode)
                myWebChromeClient()

                myWebViewClient(input)
                myJSInterface()

                setOnTouchListener(this@WebViewFragment)

//                refresh.setOnClickListener { runJS(Javascript.refreshPage) }
//                enterCreds.setOnClickListener{ runJS(AllPaanel.enterCreds("Klraj543", "Raj909090"))}
//                enterCreds.setOnClickListener { loginWith("D54321", "Loky8080") }
//                enterCreds.setOnClickListener{ runJS(AllPaanel.CLICK_ODDS_BACK_1)}
//                enterCreds.setOnClickListener{ runJS(AllPaanel.ENTER_BET)}
//                enterCreds.setOnClickListener{ runJS(AllPaanel.CLICK_PLACE_BET)}

//                prefsManager.save(PREF_APP_URL, input.url)
                loadUrl(input.url)

//                Service Worker URL to test ServiceWorker Intercept
//                loadUrl("https://developers.google.com/web/fundamentals/primers/service-workers/")
            }

//            watchLiveData(userViewModel.currentLoggedInUser) {
//                if (it == null) {
////                    navActionUp()
//                }
//            }

            runtime = Runtime.getRuntime()
            instrumentation = Instrumentation()


        }

        requireActivity().onBackPressedDispatcher.addCallback {
            showExitConfirmationDialog()
        }


//        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
//Instrumentation().uiAutomation.injectInputEvent()

    }

    private lateinit var runtime: Runtime

//    private fun loginWithRT(username: String, pass: String) {
//        runCatching {
//            runtime.apply {
//                pressTab()
//                Thread.sleep(1000)
//                enterText(username)
//                Thread.sleep(1000)
//                pressTab()
//                Thread.sleep(1000)
//                enterText(pass)
//                Thread.sleep(1000)
//                pressEnter()
//            }
//        }.onFailure {
//            it.printStackTrace()
//        }
//
//
////        device.apply {
////            pressTab()
////            enterText(username)
////            pressTab()
////            enterText(pass)
////            pressEnter()
////        }
//    }

    private fun loginWith(u: String, p: String) = loginWithJS(u, p)
    private lateinit var instrumentation: Instrumentation
//    private fun loginWithI(username: String, pass: String) {
//        runCatching {
//
////            val input = BaseInputConnection(binding.webView)
//            lifecycleScope.launch(ioDispatcher) {
//                withContext(mainDispatcher) {
//                    binding.webView.runJS(AllPaanel.FOCUS_USERNAME)
//                    delay(1000)
//                }
//                instrumentation.sendStringSync(username)
//                delay(1000)
//                withContext(mainDispatcher) {
//                    binding.webView.runJS(AllPaanel.FOCUS_PASSWORD)
//                    delay(1000)
//                }
//                instrumentation.sendStringSync(pass)
//                delay(1000)
//                withContext(mainDispatcher) {
//                    binding.webView.runJS(AllPaanel.CLICK_LOGIN_BUTTON)
//                }
//            }
//
//        }.onFailure {
//            it.printStackTrace()
//        }
//
//
////        device.apply {
////            pressTab()
////            enterText(username)
////            pressTab()
////            enterText(pass)
////            pressEnter()
////        }
//    }

    private fun loginWithJS(username: String, pass: String) {
        runCatching {
//            val input = BaseInputConnection(binding.webView)
            binding.webView.runJS(AllPaanel.enterCreds(username, pass))

        }.onFailure {
            it.printStackTrace()
        }


//        device.apply {
//            pressTab()
//            enterText(username)
//            pressTab()
//            enterText(pass)
//            pressEnter()
//        }
    }

    private fun UiDevice.enterText(text: String) = executeShellCommand("input text $text")
    override fun onResume() {
        super.onResume()
        ENABLE_PING = false
    }
//    private lateinit var device: UiDevice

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
}

private fun Runtime.pressTab() = pressKey(61)
private fun Runtime.pressEnter() = pressKey(66)


private fun Runtime.enterText(s: String) = exec("input text $s")
private fun Runtime.pressKey(i: Int) = exec("input keyevent $i")
private fun UiDevice.pressTab() = pressKeyCode(61)
