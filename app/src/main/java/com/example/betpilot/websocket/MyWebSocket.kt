package com.example.betpilot.websocket

import com.example.betpilot.Backend.WS_URL
import com.example.betpilot.helpers.helpers.ioDispatcher
import com.example.betpilot.helpers.helpers.log
import com.example.betpilot.helpers.helpers.logDebug
import com.example.betpilot.helpers.helpers.mainScope
import com.example.betpilot.toJson
import com.example.models.WapisBhejWSPayload
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.Channel.Factory.UNLIMITED
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import java.util.Date
import java.util.concurrent.TimeUnit

val okHttpClientWS
    get() = OkHttpClient.Builder().apply {
        connectTimeout(100, TimeUnit.SECONDS)
        readTimeout(100, TimeUnit.SECONDS)
        writeTimeout(100, TimeUnit.SECONDS)
//        addInterceptor(headerInterceptor)
//        if (ENABLE_API_LOGS) {
//            addInterceptor(
//                HttpLoggingInterceptor().apply {
//                    setLevel(HttpLoggingInterceptor.Level.BODY)
//                }
//            )
//        }
    }.build()


fun wsRequest(): Request {
    val websocketURL = WS_URL

    return Request.Builder()
        .url(websocketURL)
        .build()
}


var webSocket: WebSocket? = null

fun initiateWS() {
    logDebug("initiateWS() called")
    webSocket?.cancel()

    webSocket =
        okHttpClientWS.newWebSocket(wsRequest(), MyWebSocketListener)
}

val incoming = Channel<String>(
    capacity = UNLIMITED,
    onBufferOverflow = BufferOverflow.DROP_OLDEST
){
    logDebug("Undelivered String: $it")
}

val incomingWsMessages = MutableSharedFlow<String>(
    replay = 1,
    onBufferOverflow = BufferOverflow.DROP_OLDEST
)

fun sendOnWs(msg: String){
    logDebug( "sendOnWs() called with: msg = $msg")
    webSocket?.send(msg)
}



object MyWebSocketListener: HelperBaseWebSocketListener() {

    override fun onMessage(webSocket: WebSocket, text: String) {
        super.onMessage(webSocket, text)

        mainScope.launch(ioDispatcher) {
            incoming.send(text)
            incomingWsMessages.emit(text)
        }

    }
}

open class HelperBaseWebSocketListener : WebSocketListener() {

    override fun onOpen(webSocket: WebSocket, response: Response) {
        super.onOpen(webSocket, response)
        log("onOpen() called with: webSocket = $webSocket, response = $response")
        log("onOpen:")


        webSocket.send("Android Device Connected")

        webSocket.send(WapisBhejWSPayload(joBhejnaHai = Date().time).toJson())
    }

    override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
        log( "onMessage() called with: webSocket = $webSocket, bytes = $bytes")
        super.onMessage(webSocket, bytes)
    }

    override fun onMessage(webSocket: WebSocket, text: String) {
        log("onMessage() called with: webSocket = $webSocket, text = $text")
        super.onMessage(webSocket, text)
    }

    override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
        log(
            "onClosing() called with: webSocket = $webSocket, code = $code, reason = $reason"
        )
        super.onClosing(webSocket, code, reason)
    }

    override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
        log("onClosed() called with: webSocket = $webSocket, code = $code, reason = $reason")
        super.onClosed(webSocket, code, reason)
    }

    override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
        log("onFailure() called with: webSocket = $webSocket, t = $t, response = $response")
        super.onFailure(webSocket, t, response)
        initiateWS()
    }
}
