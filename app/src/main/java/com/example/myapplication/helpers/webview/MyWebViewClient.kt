package com.example.myapplication.helpers.webview

import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.myapplication.constant.FAIRBET7
import com.example.myapplication.helpers.MLog
import com.example.myapplication.helpers.TracerViewModel
import com.example.myapplication.helpers.injectJsFromUrl
import com.example.myapplication.helpers.injectVariable
import java.io.ByteArrayInputStream


class MyWebViewClient(
    private val input: Input,
    private val webViewViewModel: TracerViewModel?
) : WebViewClient() {
    companion object {
        private const val TAG = "MyWebViewClient"
    }

    override fun onPageFinished(view: WebView?, url: String?) {
        MLog.d(TAG, "onPageFinished: called")
        webViewViewModel?.addLogs("Loaded URL: $url")
        view?.apply {
            injectJsFromUrl(FAIRBET7.SocketScript.ID, FAIRBET7.SocketScript.URL)
            injectJsFromUrl(FAIRBET7.BookScript.ID, FAIRBET7.BookScript.URL)
            injectJsFromUrl(FAIRBET7.CustomScript.ID, FAIRBET7.CustomScript.URL)
            injectVariable("bookmarkStake", input.bookMarkStake)
            injectVariable("fancyStake", input.fancyStake)
            injectVariable("isAdmin", input.isAdmin.toString())
            injectVariable("token", input.token)
        }

    }

    override fun shouldInterceptRequest(
        webView: WebView?,
        webResourceRequest: WebResourceRequest
    ): WebResourceResponse? {
        MLog.d(
            TAG,
            "shouldInterceptRequest() called with: webView = $webView, webResourceRequest = ${webResourceRequest.url}"
        )
        webResourceRequest.url.toString().let { url ->
            FAIRBET7.BLOCKED_URLS.find { url.contains(it, true) }?.let {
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
    webViewViewModel: TracerViewModel? = null
) {
    webViewClient = MyWebViewClient(input, webViewViewModel)
}

data class Input(
    val bookMarkStake: String,
    val fancyStake: String,
    val isAdmin: Boolean,
    val token: String
)