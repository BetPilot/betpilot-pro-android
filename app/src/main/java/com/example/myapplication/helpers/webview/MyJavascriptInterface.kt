package com.example.myapplication.helpers.webview

import android.webkit.JavascriptInterface
import android.webkit.WebView
import com.example.myapplication.helpers.MLog
import com.example.myapplication.helpers.TracerViewModel
import com.example.myapplication.helpers.webview.WebView.JAVASCRIPT_INTERFACE_NAME

class MyJavascriptInterface(private val tracerViewModel: TracerViewModel?) {
    companion object {
        private const val TAG = "MyJavascriptInterface"
    }

    @JavascriptInterface
    fun clickEvent(item: String) {
        MLog.d(TAG, "clickPerfomed() called")
        tracerViewModel?.addLogs("$item clicked")
    }

}

fun WebView.myJSInterface(tracerViewModel: TracerViewModel? = null) {
    addJavascriptInterface(
        MyJavascriptInterface(tracerViewModel),
        JAVASCRIPT_INTERFACE_NAME
    )
}
