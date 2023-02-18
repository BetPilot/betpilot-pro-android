package com.example.alpha.ui.webview

import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebStorage
import android.webkit.WebView
import android.widget.Toast
import androidx.activity.addCallback
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.alpha.BuildConfig
import com.example.alpha.databinding.FragmentDashboardBinding
import com.example.alpha.helpers.MLog
import com.example.alpha.helpers.navActionUp
import com.example.alpha.helpers.showSToast
import com.example.alpha.helpers.utils.showAlertDialog
import com.example.alpha.helpers.watchLiveData
import com.example.alpha.helpers.webview.*
import com.example.alpha.ui.home.InputViewModel
import com.example.alpha.ui.login.RoomViewModel
import com.example.alpha.ui.login.UserViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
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

            watchLiveData(userViewModel.currentLoggedInUser) {
                if (it == null) {
                    navActionUp()
                }
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback {
            showExitConfirmationDialog()
        }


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
        token = userViewModel.currentLoggedInUser.value!!.token,
        socketUser = userViewModel.currentLoggedInUser.value!!.id,
        allowedSites = roomViewModel.roomResult.value!!.success!!.allowedSites,
        ignorePatterns = roomViewModel.roomResult.value!!.success!!.ignorePatterns,
        scriptEndpoint = roomViewModel.roomResult.value!!.success!!.scriptEndpoint,
        room = roomViewModel.roomResult.value!!.success!!.room
    )
}