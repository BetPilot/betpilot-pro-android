package com.example.betpilot.khatu

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.betpilot.ENABLE_INFINITE_MATCH_BET_BOOK_LOOP
import com.example.betpilot.KHATU_BETBOOK_GAP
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch


val khatuMatchBetBook: MutableStateFlow<KhatuBetBookResponse?> = MutableStateFlow(null)

var khatuMatchBetBookJob: Job? = null

fun startMarketBetBookJob() {
    logDebug("balanceEnquiry() called")
    khatuMatchBetBookJob?.cancel()

    khatuMatchBetBookJob = mainScope.launch(ioDispatcher) {

        ProcessLifecycleOwner.get().repeatOnLifecycle(Lifecycle.State.STARTED) {

            while (true) {
                var atleastOnce = false
                traceCatching {
                    if (isActive) {

                        if (PREF_APP_TOKEN.value() == null) {
                            log("ABORT! No Website Token")
                            return@traceCatching
                        }

                        if (PREF_WEBSITE_TOKEN.value() == null) {
                            log("ABORT! No Website Token")
                            return@traceCatching
                        }

                        if (PREF_MATCH_ID.value() == null) {
                            log("ABORT! No Match Id")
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
