package com.example.alpha.ui.webview

import AllPaanel
import android.app.Instrumentation
import android.content.DialogInterface
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebStorage
import android.webkit.WebView
import androidx.activity.addCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.test.uiautomator.UiDevice
import com.example.alpha.BuildConfig
import com.example.alpha.databinding.FragmentDashboardBinding
import com.example.alpha.helpers.Javascript
import com.example.alpha.helpers.MLog
import com.example.alpha.helpers.navActionUp
import com.example.alpha.helpers.runJS
import com.example.alpha.helpers.utils.showAlertDialog
import com.example.alpha.helpers.watchLiveData
import com.example.alpha.helpers.webview.*
import com.example.alpha.toJson
import com.example.alpha.ui.home.InputViewModel
import com.example.alpha.ui.login.RoomViewModel
import com.example.alpha.ui.login.UserViewModel
import com.example.alpha.utils.ioDispatcher
import com.example.alpha.utils.mainDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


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

        return binding.root
    }

    override fun onDestroyView() {
        MLog.d(TAG, "onDestroyView() called")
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
        MLog.d(
            TAG,
            "onViewCreated() called with: view = $view, savedInstanceState = $savedInstanceState"
        )
        binding.apply {
            webView.apply {
                val input = createInput(inputViewModel, userViewModel, roomViewModel)
                myWebSettings()
                registerForContextMenu(webView)
                WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG)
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


                loadUrl(input.url)
            }

            watchLiveData(userViewModel.currentLoggedInUser) {
                if (it == null) {
//                    navActionUp()
                }
            }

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
