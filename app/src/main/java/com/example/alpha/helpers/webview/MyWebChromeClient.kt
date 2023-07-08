package com.example.alpha.helpers.webview

import android.util.Log
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebView
import com.example.alpha.JS_LOG_TAG
import com.example.alpha.LOG_TAG
import com.example.alpha.MyApplication
import com.example.alpha.helpers.MLog
import com.example.alpha.helpers.TracerViewModel
import com.example.alpha.helpers.jslog
import com.example.alpha.helpers.log
import com.example.alpha.helpers.showSToast

class MyWebChromeClient(private val tracerViewModel: TracerViewModel?) : WebChromeClient() {
    companion object {
        private const val TAG = "MyWebChromeClient"
    }

    override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
//        MLog.d(TAG, "onConsoleMessage() called with: consoleMessage = ${consoleMessage?.message()}")
        jslog(consoleMessage?.message())
        tracerViewModel?.addConsoleLogs(consoleMessage?.message())
        return true
    }
}

fun WebView.myWebChromeClient(tracerViewModel: TracerViewModel? = null) {
    webChromeClient = MyWebChromeClient(tracerViewModel)
}