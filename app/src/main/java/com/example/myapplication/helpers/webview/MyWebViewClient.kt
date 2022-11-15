package com.example.myapplication.helpers.webview

import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.myapplication.constant.FAIRBET7
import com.example.myapplication.helpers.MLog
import com.example.myapplication.helpers.TracerViewModel
import com.example.myapplication.helpers.injectJsFromString
import com.example.myapplication.helpers.injectJsFromUrl
import java.io.ByteArrayInputStream


class MyWebViewClient(private val webViewViewModel: TracerViewModel?) : WebViewClient() {
    companion object {
        private const val TAG = "MyWebViewClient"
    }

    override fun onPageFinished(view: WebView?, url: String?) {
        MLog.d(TAG, "onPageFinished: called")
        webViewViewModel?.addLogs("Loaded URL: $url")
        view?.injectJsFromUrl(FAIRBET7.BOOK_SCRIPT, "best")
        // TODO: use this for variables injecting, for bookMarkStake, etc..
        // view?.injectJsFromString("bookmarkStake=100;")
        view?.injectJsFromUrl(FAIRBET7.SOCKETIO_SCRIPT, "bestSocket")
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

fun WebView.myWebViewClient(webViewViewModel: TracerViewModel?) {
    webViewClient = MyWebViewClient(webViewViewModel)
}