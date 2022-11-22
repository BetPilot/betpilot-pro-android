package com.example.myapplication.helpers.webview

import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.myapplication.constant.FAIRBET7
import com.example.myapplication.helpers.*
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
            val jsStrings = listOf(
                "var bookmarkStake = ${input.bookMarkStake}; window.bookmarkStake = bookmarkStake;",
                "var fancyStake = ${input.fancyStake}; window.fancyStake = fancyStake;",
                "var isAdmin = ${input.isAdmin.toString()}; window.isAdmin = isAdmin;",
                "var token = \"${input.token}\"; window.token = token;",
                "var socketUser = \"${input.socketUser}\"; window.socketUser = socketUser;",
                "var roomName = \"${input.room}\"; window.roomName = roomName;"
            )
            val jsStringData = jsStrings.joinToString(separator = " ")

            injectJsFromUrl(FAIRBET7.BookScript.ID, FAIRBET7.BookScript.URL, jsStringData)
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
    val url: String,
    val bookMarkStake: String,
    val fancyStake: String,
    val isAdmin: Boolean,
    val token: String,
    val socketUser: String,
    val room: String
)