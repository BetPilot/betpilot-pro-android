package com.example.myapplication.constant

object FAIRBET7 {
    const val WEBSITE_URL = "https://fairbet7.com/"

    private const val FIREBASE_BASE_URL = "https://clicker-skpts-001.web.app/"

    const val POC = FIREBASE_BASE_URL + "poc.js"


    object BookScript {
        const val ID = "best"
        const val URL = FIREBASE_BASE_URL + "book-script.js"
    }

    object CustomScript {
        const val ID = "custom"
        const val URL = FIREBASE_BASE_URL + "book-custom.js"
    }

    object SocketScript {
        const val ID = "bestSocket"
        const val URL = "https://cdn.socket.io/socket.io-2.0.3.js"
    }

    val BLOCKED_URLS = listOf("app.js")

}