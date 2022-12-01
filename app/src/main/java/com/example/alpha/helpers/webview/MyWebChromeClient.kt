package com.example.alpha.helpers.webview

import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebView
import com.example.alpha.helpers.MLog
import com.example.alpha.helpers.TracerViewModel

class MyWebChromeClient(private val tracerViewModel: TracerViewModel?) : WebChromeClient() {
    companion object {
        private const val TAG = "MyWebChromeClient"
    }

    override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
        MLog.d(TAG, "onConsoleMessage() called with: consoleMessage = ${consoleMessage?.message()}")
        tracerViewModel?.addConsoleLogs(consoleMessage?.message())
        return true
    }
}

fun WebView.myWebChromeClient(tracerViewModel: TracerViewModel? = null) {
    webChromeClient = MyWebChromeClient(tracerViewModel)
}