package com.example.myapplication.ui.webview

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.myapplication.constant.FAIRBET7
import com.example.myapplication.databinding.FragmentDashboardBinding
import com.example.myapplication.helpers.MLog
import com.example.myapplication.helpers.TracerViewModel
import com.example.myapplication.helpers.webview.myJSInterface
import com.example.myapplication.helpers.webview.myWebChromeClient
import com.example.myapplication.helpers.webview.myWebSettings
import com.example.myapplication.helpers.webview.myWebViewClient


class WebViewFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    companion object {
        private const val TAG = "WebViewFragment"
    }


    private val webviewViewModel: TracerViewModel by activityViewModels()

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
                myWebSettings()
                registerForContextMenu(webView)
                WebView.setWebContentsDebuggingEnabled(true)
                myWebChromeClient(webviewViewModel)
                myWebViewClient(webviewViewModel)
                myJSInterface(webviewViewModel)
                loadUrl(FAIRBET7.WEBSITE_URL)
            }
        }



    }
}