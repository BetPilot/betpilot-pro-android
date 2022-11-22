package com.example.myapplication.ui.webview

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.*
import android.webkit.WebView
import android.widget.Toast
import androidx.activity.addCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.BuildConfig
import com.example.myapplication.constant.FAIRBET7
import com.example.myapplication.databinding.FragmentDashboardBinding
import com.example.myapplication.helpers.MLog
import com.example.myapplication.helpers.navActionUp
import com.example.myapplication.helpers.showSToast
import com.example.myapplication.helpers.webview.*
import com.example.myapplication.ui.home.InputViewModel
import com.example.myapplication.ui.login.RoomViewModel
import com.example.myapplication.ui.login.UserViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch


class WebViewFragment : Fragment() {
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
                loadUrl(input.url)
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback {
            if (isBackPressed) {
                toast?.cancel()
                navActionUp()
            } else {
                toast = showSToast("Press back again to exit.")
                isBackPressed = true
            }
            lifecycleScope.launch {
                delay(3000)
                if (isActive)
                    isBackPressed = false
            }
        }


    }

    private var toast: Toast? = null

    private fun createInput(
        inputViewModel: InputViewModel,
        userViewModel: UserViewModel,
        roomViewModel: RoomViewModel
    ) = Input(
        url = inputViewModel.url.value!!,
        bookMarkStake = inputViewModel.bookMarkStake.value!!,
        fancyStake = inputViewModel.fancyStake.value!!,
        isAdmin = inputViewModel.isAdmin.value!!,
        token = userViewModel.currentLoggedInUser.value!!.token,
        socketUser = userViewModel.currentLoggedInUser.value!!.id,
        room = roomViewModel.roomResult.value!!.success!!.room
    )
}