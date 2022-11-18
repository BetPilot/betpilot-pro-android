package com.example.myapplication.helpers

import android.util.Base64
import android.util.Log
import android.webkit.WebView
import java.io.InputStream

const val TAG = "WebViewExtensions"

fun WebView.injectJsFromAsset(file: String) {
    MLog.d(TAG, "injectJsFromAsset() called with: file = $file")
    try {
        val inputStream: InputStream = context.assets.open(file)
        val buffer = ByteArray(inputStream.available())
        inputStream.read(buffer)
        inputStream.close()
        val encoded: String = Base64.encodeToString(buffer, Base64.NO_WRAP)
        loadUrl(
            "javascript:(function() {" +
                    "var parent = document.getElementsByTagName('head').item(0);" +
                    "var script = document.createElement('script');" +
                    "script.type = 'text/javascript';" +
                    "script.innerHTML = window.atob('" + encoded + "');" +
                    "parent.appendChild(script)" +
                    "})()"
        )
    } catch (e: Exception) {
        e.printStackTrace()
    }
}


fun WebView.injectJsFromString(jsString: String) {
    MLog.d(TAG, "injectJsFromString() called with: jsString = $jsString")
    loadUrl(
        """
        javascript:(function h() {
            let intervalId = setInterval(() => {
                if (document.head) {
                    "$jsString";
                    clearInterval(intervalId);
                } else {
                    console.log("head is undefined");
                }
            }, 100);
            })();
        """
    )
}

fun WebView.injectJsFromUrl(id: String, url: String) {
    MLog.d(TAG, "injectJsFromUrl() called with: id = $id, url = $url")
    loadUrl(
        """
        javascript:(function h() {
            const script = document.createElement('script');
            var src = "$url";
            script.src = src;
            script.id = "$id";
            var bookmakerStake = '';
            var fancyStake = '';
            let intervalId = setInterval(() => {
                if (document.head) {
                    document.head.appendChild(script);
                    clearInterval(intervalId);
                } else {
                    console.log("head is undefined");
                }
            }, 100);
            })();
        """
    )
}

fun WebView.injectVariable(varName: String, value: String) {
    injectJsFromString("window.$varName = $value")
}