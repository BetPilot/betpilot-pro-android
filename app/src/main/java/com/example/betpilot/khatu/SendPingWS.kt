package com.example.betpilot.khatu

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.betpilot.ENABLE_INFINITE_PING
import com.example.betpilot.ENABLE_PRO_MODE
import com.example.betpilot.PING_INTERVAL
import com.example.betpilot.helpers.helpers.createNewDispatcher
import com.example.betpilot.helpers.helpers.ioDispatcher
import com.example.betpilot.helpers.helpers.logDebug
import com.example.betpilot.helpers.helpers.logw
import com.example.betpilot.helpers.helpers.mainScope
import com.example.betpilot.helpers.helpers.traceCatching
import com.example.betpilot.models.SabkoBhejPayload
import com.example.betpilot.models.WSPayload
import com.example.betpilot.state.PREF_APP_ROLE
import com.example.betpilot.state.PREF_APP_TOKEN
import com.example.betpilot.state.PREF_WEBSITE_TOKEN
import com.example.betpilot.toJson
import com.example.betpilot.websocket.sendOnWs
import com.example.betpilot.websocket.serverWapisBhej
import com.example.pro.khatu.value
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val TAG = "SendPingWS"

var ENABLE_PING = true && ENABLE_PRO_MODE
    set(value) {
        if (!value) {
            wsPingJob?.cancel()
        }
        field = value
    }

//val wsPing: MutableStateFlow<Long> = MutableStateFlow(-1L)

var wsPingJob: Job? = null

fun startWsPingJob() {
    logDebug("startWsPingJob() called", tag = TAG)
    if (!ENABLE_PING) {
        return
    }

    wsPingJob?.cancel()
    wsPingJob = mainScope.launch(createNewDispatcher) {

        ProcessLifecycleOwner.get().repeatOnLifecycle(Lifecycle.State.STARTED) {

            while (true) {
                var atleastOnce = false
                traceCatching {
                    if (isActive) {

                        if (PREF_APP_TOKEN.value() == null) {
                            logDebug("ABORT! No App Token", tag = TAG)
                            return@traceCatching
                        }

                        if (PREF_WEBSITE_TOKEN.value() == null) {
                            logDebug("ABORT! No Website Token", tag = TAG)
                            return@traceCatching
                        }

                        val role = PREF_APP_ROLE.value()
                        val ifPilot = role.equals("pilot", true)
//                        if (!ifPilot) {
//                            logDebug("ABORT! No ping sending! Not a pilot", tag = TAG)
//                            return@traceCatching
//                        }

                        if (ifPilot) {
                            sendOnWs(
                                SabkoBhejPayload(
                                    data = WSPayload(
                                        action = "ping-bhej-rha-hun",
                                    ).toJson()
                                ).toJson()
                            )
                        }

                        serverWapisBhej(System.currentTimeMillis())


//                        if (PREF_MATCH_ID.value() == null) {
//                            logDebug("ABORT! No Match Id", tag = TAG)
//                            return@traceCatching
//                        }
//
//                        val res = khatuApi.betBook().body()!!
//
//
//                        log("Emitting $res from khatuMatchBetBook")
//
//                        khatuMatchBetBook.emit(res)

                        atleastOnce = true

                    }
                }

                if (atleastOnce) {
                    if (!ENABLE_INFINITE_PING) {
                        repeat(15) { logw("$it Ping Infinite Loop is not enabled") }
                        break
                    }
                }


                delay(PING_INTERVAL)
            }
        }
    }
}
