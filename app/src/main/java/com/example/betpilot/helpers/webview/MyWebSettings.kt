package com.example.betpilot.helpers.webview

import android.webkit.WebSettings
import android.webkit.WebView

fun WebView.myWebSettings() {
    val chromeMobileUserAgent = "Mozilla/5.0 (Linux; Android 11) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/108.0.0.0 Mobile Safari/537.36"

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
        userAgentString = chromeMobileUserAgent
    }
}