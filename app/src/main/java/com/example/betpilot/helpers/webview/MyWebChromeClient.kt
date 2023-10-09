package com.example.betpilot.helpers.webview

import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebView
import com.example.betpilot.helpers.MLog
import com.example.betpilot.helpers.TracerViewModel
import com.example.betpilot.helpers.jslog

class MyWebChromeClient(private val tracerViewModel: TracerViewModel?) : WebChromeClient() {
    companion object {
        private const val TAG = "MyWebChromeClient"
    }

    override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
        MLog.d(TAG, "WebConsole: ${consoleMessage?.message()}")
        jslog("[${consoleMessage?.messageLevel()}] ${consoleMessage?.message()}")
        tracerViewModel?.addConsoleLogs(consoleMessage?.message())
        return true
    }
}

fun WebView.myWebChromeClient(tracerViewModel: TracerViewModel? = null) {
    webChromeClient = MyWebChromeClient(tracerViewModel)
}