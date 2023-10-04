package com.example.betpilot.websocket

import com.example.betpilot.ENABLE_PRO_MODE
import com.example.betpilot.RECEIVE_WS_BETS_FOR_PASSENGERS_ONLY
import com.example.betpilot.RECEIVE_WS_FROM_OUR_PILOT_ONLY
import com.example.betpilot.firebaseWsUrl
import com.example.betpilot.helpers.helpers.ioDispatcher
import com.example.betpilot.helpers.helpers.log
import com.example.betpilot.helpers.helpers.logDebug
import com.example.betpilot.helpers.helpers.logw
import com.example.betpilot.helpers.helpers.mainScope
import com.example.betpilot.helpers.helpers.traceCatching
import com.example.betpilot.models.WapisBhejWSPayload
import com.example.betpilot.state.PREF_APP_OUR_PILOT
import com.example.betpilot.state.PREF_APP_ROLE
import com.example.betpilot.state.PREF_APP_USERNAME
import com.example.betpilot.toJson
import com.example.pro.khatu.value
import com.google.gson.Gson
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.Channel.Factory.UNLIMITED
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import java.util.concurrent.TimeUnit

var ENABLE_WEB_SOCKET = true && ENABLE_PRO_MODE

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
//    val websocketURL = WS_URL
    val websocketURL = firebaseWsUrl

    return Request.Builder()
        .url(websocketURL)
        .build()
}


var webSocket: WebSocket? = null

fun initiateWS() {
    logDebug("initiateWS() called", TAG)

    if (!ENABLE_WEB_SOCKET) {
        return
    }

    if (isMySocketOpen) {
        logDebug("initiateWS: Socket already open", TAG)
        return
    }
    webSocket?.cancel()

    webSocket =
        okHttpClientWS.newWebSocket(wsRequest(), MyWebSocketListener)
}

val incomingPlaceBets = Channel<String>(
    capacity = UNLIMITED,
    onBufferOverflow = BufferOverflow.DROP_OLDEST
) {
    logDebug("Undelivered String: $it", TAG)
}

//val incomingWsMessages = MutableSharedFlow<String>()

fun sendOnWs(msg: String) {
    logDebug("sendOnWs() called with: msg = $msg")

    traceCatching {

        if (!isMySocketOpen) {
            logDebug("sendOnWS: WebSocket is not yet open")
            return
        }

        webSocket?.send(msg)
    }
}

var isMySocketOpen = false
    set(value) {
        logDebug("Setting isMySocketOpen to $value", tag = TAG)
        field = value
    }

const val TAG = "MyWebSocket"

const val WS_ACTION_PING = "ping-bhej-rha-hun"
const val WS_ACTION_BET = "bet-place-kr-de"
const val WS_ACTION_ECHO = "wapis-bhej-diya"
const val WS_ACTION_REQUEST_ECHO = "wapis-bhej"

val pingFromOurPilot = MutableStateFlow(0L)
val pingFromServer = MutableStateFlow(0L)


fun serverWapisBhej(joBhejnaHai: Any?) {

    traceCatching {

        if (PREF_APP_USERNAME.value() == null) {
            logDebug("serverWapisBhej: ABORT! No App Username", tag = TAG)
            return@traceCatching
        }

        sendOnWs(WapisBhejWSPayload(joBhejnaHai).toJson())
    }
}

val currentMs
    get() = System.currentTimeMillis()

object MyWebSocketListener : HelperBaseWebSocketListener() {

    override fun onMessage(webSocket: WebSocket, text: String) {
        super.onMessage(webSocket, text)

        mainScope.launch(ioDispatcher) {

            traceCatching {
                val wsPayload = Gson().fromJson(text, WapisBhejWSPayload::class.java)

                if (wsPayload.action == WS_ACTION_ECHO) {

                    logDebug("Ping from server received", tag = TAG)
                    pingFromServer.emit(currentMs - (wsPayload.data as Double).toLong())
//                    pingFromServer.emit(System.currentTimeMillis() - wsPayload.creationDate)
                    return@traceCatching
                }


                val ourPilot = PREF_APP_OUR_PILOT.value()
                if (!ourPilot.equals(wsPayload.creatorId, true)
                    && RECEIVE_WS_FROM_OUR_PILOT_ONLY
                ) {
                    log("ABORT! Not our pilot - ${wsPayload.creatorId}, our pilot: $ourPilot")
                    return@traceCatching

                }

                when (wsPayload.action) {
                    WS_ACTION_BET -> {

                        if (!PREF_APP_ROLE.value().equals("passenger", true)
                            && RECEIVE_WS_BETS_FOR_PASSENGERS_ONLY
                        ) {
                            log("ABORT! Not a passenger")
                            return@traceCatching
                        }

                        logDebug("Sending in incoming place bets", tag = TAG)
                        incomingPlaceBets.send(text)
                    }

                    WS_ACTION_PING -> {
                        logDebug("Ping from pilot received")
                        pingFromOurPilot.emit(currentMs - wsPayload.creationDate)
                    }

                    else -> {
                        logw("Unhandled case: ${wsPayload.action}")
                    }
                }


//            incomingWsMessages.emit(text)
            }

        }

    }

    override fun onOpen(webSocket: WebSocket, response: Response) {
        super.onOpen(webSocket, response)
        isMySocketOpen = true


        sendOnWs("Android Device Connected")

//        serverWapisBhej(currentMs)
//            sendOnWs(WapisBhejWSPayload(joBhejnaHai = Date().time).toJson())
    }


    override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
        super.onClosed(webSocket, code, reason)

        isMySocketOpen = false
    }

    override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
        super.onFailure(webSocket, t, response)

        t.printStackTrace()

        isMySocketOpen = false


        mainScope.launch(ioDispatcher) {
            delay(5000L)
            initiateWS()
        }
    }
}

open class HelperBaseWebSocketListener : WebSocketListener() {

    override fun onOpen(webSocket: WebSocket, response: Response) {
        super.onOpen(webSocket, response)
        log("onOpen() called with: webSocket = $webSocket, response = $response")
        log("onOpen:")

    }

    override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
        log("onMessage() called with: webSocket = $webSocket, bytes = $bytes")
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
    }
}
