package com.example.websockets

import com.example.betpilot.Backend.WS_URL
import okhttp3.OkHttpClient
import okhttp3.Request

val okHttpClientWS
    get() = OkHttpClient()


fun wsRequest(): Request {
    val websocketURL = WS_URL

    return Request.Builder()
        .url(websocketURL)
        .build()
}
