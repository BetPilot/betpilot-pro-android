package com.example.websockets

import com.example.betpilot.Backend.WS_URL
import com.example.pro.khatu.value
import com.example.state.PREF_APP_USERNAME
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.Date

val okHttpClientWS
    get() = OkHttpClient()


fun wsRequest(): Request {
    val websocketURL = WS_URL

    return Request.Builder()
        .url(websocketURL)
        .build()
}

data class WapisBhejPayload(

    val action: String = "wapis-bhej",

    val joBhejnaHai: Any?,
) : BasePayload()


open class BasePayload(
    val creationDate: Date = Date(),
    val creatorId: String = PREF_APP_USERNAME.value()!!,
)
