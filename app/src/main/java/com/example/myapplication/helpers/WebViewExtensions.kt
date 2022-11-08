package com.example.myapplication.helpers

import android.util.Base64
import android.webkit.WebView
import java.io.InputStream

fun WebView.injectJsFromAsset(file: String) {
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

fun WebView.injectJsFromUrl(url: String) {
    loadUrl(
        """
        javascript:(function h() {
            const script = document.createElement('script');
            var src = "$url";
            script.src = src;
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