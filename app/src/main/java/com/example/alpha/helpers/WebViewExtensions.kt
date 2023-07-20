package com.example.alpha.helpers

import android.util.Base64
import android.util.Log
import android.webkit.WebView
import com.example.alpha.JS_LOG_TAG
import com.example.alpha.LOG_TAG
import com.example.alpha.helpers.Javascript.scriptFooter
import com.example.alpha.helpers.Javascript.scriptHeader
import com.example.alpha.helpers.Javascript.standardJSFunctions
import java.io.InputStream

const val TAG = "WebViewExtensions"

fun WebView.injectJsFromAsset(file: String, prependStatements: String = "") {
    MLog.d(
        TAG,
        "injectJsFromAsset() called with: file = $file, prependStatements = $prependStatements"
    )
    try {
        val inputStream: InputStream = context.assets.open(file)
        val buffer = ByteArray(inputStream.available())
        inputStream.read(buffer)
        inputStream.close()
        val encoded: String = Base64.encodeToString(buffer, Base64.NO_WRAP)
        loadUrl(
            """
            javascript:(function() {
                $prependStatements;
                var parent = document.getElementsByTagName('head').item(0);
                var script = document.createElement('script');
                script.type = 'text/javascript';
                script.innerHTML = window.atob('$encoded');
                parent.appendChild(script);
            })()
            """.trimIndent()
        )
    } catch (e: Exception) {
        e.printStackTrace()
    }
}


fun WebView.injectJsFromString(jsString: String) {
    MLog.d(TAG, "injectJsFromString() called with: jsString = $jsString")
    loadUrl(
        """
        javascript:var "$jsString";
        """
    )
}

fun WebView.injectJsFromUrl(id: String, url: String, jsStrings: String = "") {
    MLog.d(TAG, "injectJsFromUrl() called with: id = $id, url = $url, jsStrings = $jsStrings")
    loadUrl(
        """
        javascript:(function h$id() {
        
                console.log('Injecting Script from URL');

                const script = document.createElement('script');
                $jsStrings
                var src = "$url";
                script.src = src;
                script.id = "$id";
                let intervalId = setInterval(() => {
                    if (document.head && !document.getElementById("$id")) {
                        document.head.appendChild(script);
                        clearInterval(intervalId);
                    } else if (document.getElementById("$id")) {
                        clearInterval(intervalId);
                    } else {
                        console.log("head is undefined");
                    }
                }, 100);
            })();
        """
    )
}

fun WebView.runJS(s: String) {
    loadUrl(
        """
            javascript:(function() {
            $standardJSFunctions
            $scriptHeader
            $s
            $scriptFooter
            })()
            """
    )
}


object Javascript {

    val standardJSFunctions = """
    const xp = (path) => document.evaluate(path, document, null, XPathResult.FIRST_ORDERED_NODE_TYPE, null).singleNodeValue;
    const sop = (s) => console.log("$JS_LOG_TAG: " + s);
   
    
""".trimIndent()

    const val scriptHeader = """sop("Executing JS Snippet");"""
    const val scriptFooter = """sop("Ends JS Snippet");"""

    const val testJS = """sop('Testing JS');"""
    const val refreshPage = """location.reload(true);"""
    const val click = """.click();"""
}