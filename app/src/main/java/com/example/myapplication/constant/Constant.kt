package com.example.myapplication.constant

const val JAVASCRIPT_INTERFACE_NAME = "android"

object XYMENAPPS {
    const val URL = "https://www.xymenapps.com"
    const val SCRIPT = """
            console.log("script injected");
            document.evaluate("/html/body/section[1]/div/div/div/div[1]/a", document, null, XPathResult.FIRST_ORDERED_NODE_TYPE, null).singleNodeValue.addEventListener("click", function(){android.clickEvent("Download Button");});
        """
}