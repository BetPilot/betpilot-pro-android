package com.example.betpilot.helpers.webview

import android.webkit.JavascriptInterface
import android.webkit.WebView
import com.example.betpilot.helpers.MLog
import com.example.betpilot.helpers.TracerViewModel
import com.example.betpilot.helpers.helpers.log
import com.example.betpilot.helpers.webview.WebView.JAVASCRIPT_INTERFACE_NAME

class MyJavascriptInterface(private val tracerViewModel: TracerViewModel?) {
    companion object {
        private const val TAG = "MyJavascriptInterface"
    }

    @JavascriptInterface
    fun logThis(item: String?) {
        log(item.toString())
    }

}

fun WebView.myJSInterface(tracerViewModel: TracerViewModel? = null) {
    addJavascriptInterface(
        MyJavascriptInterface(tracerViewModel),
        JAVASCRIPT_INTERFACE_NAME
    )
}
