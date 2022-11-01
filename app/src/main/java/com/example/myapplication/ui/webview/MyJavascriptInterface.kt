package com.example.myapplication.ui.webview

import android.content.Context
import android.util.Log
import android.webkit.JavascriptInterface

class MyJavascriptInterface(webViewFragment: Context, private val viewModel: WebviewViewModel?) {
    companion object {
        private const val TAG = "MyJavascriptInterface"
    }

    @JavascriptInterface
    fun clickEvent(item: String) {
        Log.d(TAG, "clickPerfomed() called")
        viewModel?.addLogs("$item clicked")
    }

}
