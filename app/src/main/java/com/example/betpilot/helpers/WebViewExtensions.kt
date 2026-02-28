package com.example.betpilot.helpers

import android.util.Base64
import android.webkit.WebView
import com.example.betpilot.JS_LOG_TAG
import com.example.betpilot.helpers.Javascript.scriptFooter
import com.example.betpilot.helpers.Javascript.scriptHeader
import com.example.betpilot.helpers.Javascript.standardJSFunctions
import com.example.betpilot.helpers.helpers.log
import java.io.InputStream

fun WebView.injectJsFromUrl(id: String, url: String, jsStrings: String = "") {
    log("injectJsFromUrl() called with: id = $id, url = $url, jsStrings = $jsStrings")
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

    const val click = """.click();"""
}