package com.example.betpilot.khatu

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.betpilot.ENABLE_INFINITE_MATCH_BET_BOOK_LOOP
import com.example.betpilot.ENABLE_PRO_MODE
import com.example.betpilot.KHATU_BETBOOK_GAP
import com.example.betpilot.helpers.helpers.createNewDispatcher
import com.example.betpilot.helpers.helpers.ioDispatcher
import com.example.betpilot.helpers.helpers.log
import com.example.betpilot.helpers.helpers.logDebug
import com.example.betpilot.helpers.helpers.logw
import com.example.betpilot.helpers.helpers.mainScope
import com.example.betpilot.helpers.helpers.traceCatching
import com.example.betpilot.models.api.KhatuBetBookResponse
import com.example.betpilot.state.PREF_APP_TOKEN
import com.example.betpilot.state.PREF_MATCH_ID
import com.example.betpilot.state.PREF_WEBSITE_TOKEN
import com.example.pro.khatu.value
import com.example.pro.khatuApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.Executors

private const val TAG = "MatchBetBook"

var ENABLE_BET_BOOK = true && ENABLE_PRO_MODE
    set(value) {
        if (!value) {
            khatuMatchBetBookJob?.cancel()
        }
        field = value
    }

val khatuMatchBetBook: MutableStateFlow<KhatuBetBookResponse?> = MutableStateFlow(null)

var khatuMatchBetBookJob: Job? = null

fun startMarketBetBookJob() {
    logDebug("startMarketBetBookJob() called")
    if (!ENABLE_BET_BOOK) {
        return
    }

    khatuMatchBetBookJob?.cancel()

    khatuMatchBetBookJob = mainScope.launch(createNewDispatcher) {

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

                        if (PREF_MATCH_ID.value() == null) {
                            logDebug("ABORT! No Match Id", tag = TAG)
                            return@traceCatching
                        }

                        val res = khatuApi.betBook().body()!!


                        log("Emitting $res from khatuMatchBetBook")

                        khatuMatchBetBook.emit(res)

                        atleastOnce = true

                    }
                }

                if (atleastOnce) {
                    if (!ENABLE_INFINITE_MATCH_BET_BOOK_LOOP) {
                        repeat(15) { logw("$it Market Bet Book Infinite Loop is not enabled") }
                        break
                    }
                }


                delay(KHATU_BETBOOK_GAP)
            }
        }
    }
}
