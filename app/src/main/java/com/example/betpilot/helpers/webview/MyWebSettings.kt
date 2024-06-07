package com.example.betpilot.helpers.webview

import android.webkit.WebSettings
import android.webkit.WebView
import com.example.betpilot.fromFirebase

fun WebView.myWebSettings() {

    settings.apply {
        pluginState = WebSettings.PluginState.ON
        javaScriptCanOpenWindowsAutomatically = true
        setSupportMultipleWindows(true)
        setSupportZoom(true)
        builtInZoomControls = true
        allowFileAccess = true
        displayZoomControls = false
        domStorageEnabled = true
        useWideViewPort = true
        loadWithOverviewMode = true
        javaScriptEnabled = true
        allowFileAccessFromFileURLs = true
        allowUniversalAccessFromFileURLs = true
        mixedContentMode = 0
        setSupportZoom(true)
        databaseEnabled = true
        databasePath = "/data/data/" + context.packageName.toString() + "/databases/"
        domStorageEnabled = true
        defaultTextEncodingName = "utf-8"
        clearCache(true)
        clearHistory()
        clearSslPreferences()
        cacheMode = WebSettings.LOAD_NO_CACHE


        "webviewUserAgent".fromFirebase()
            .takeIf { it.isNotEmpty() }
            ?.let { userAgentString = it }
    }
}