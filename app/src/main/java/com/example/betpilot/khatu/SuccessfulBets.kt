package com.example.betpilot.khatu

import com.example.betpilot.KHATU_BETBOOK_GAP
import com.example.betpilot.helpers.helpers.ioDispatcher
import com.example.betpilot.helpers.helpers.log
import com.example.betpilot.helpers.helpers.logDebug
import com.example.betpilot.helpers.helpers.mainScope
import com.example.betpilot.helpers.helpers.traceCatching
import com.example.betpilot.models.api.KhatuBetBookResponse
import com.example.betpilot.state.PREF_MATCH_ID
import com.example.betpilot.state.PREF_WEBSITE_TOKEN
import com.example.pro.khatu.value
import com.example.pro.khatuApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch


val khatuBetBook: MutableStateFlow<KhatuBetBookResponse?> = MutableStateFlow(null)

var khatuBetBookJob: Job? = null

fun startBetBookJob() {
    logDebug("balanceEnquiry() called")
    khatuBetBookJob?.cancel()

    khatuBetBookJob = mainScope.launch(ioDispatcher) {
        while (true) {
            traceCatching {
                if (isActive) {

                    if (PREF_MATCH_ID.value() == null) {
                        log("ABORT! No Match Id")
                        return@traceCatching
                    }

                    val res = khatuApi.betBook().body()!!

                    khatuBetBook.emit(res)
                }
            }


            delay(KHATU_BETBOOK_GAP)
        }
    }
}
