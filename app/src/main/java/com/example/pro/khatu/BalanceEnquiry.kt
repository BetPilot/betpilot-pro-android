package com.example.pro.khatu

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.betpilot.BALANCE_ENQUIRY_GAP
import com.example.betpilot.ENABLE_INFINITE_BALANCE_LOOP
import com.example.betpilot.ENABLE_PRO_MODE
import com.example.betpilot.helpers.helpers.createNewDispatcher
import com.example.betpilot.helpers.helpers.ioDispatcher
import com.example.betpilot.helpers.helpers.log
import com.example.betpilot.helpers.helpers.logDebug
import com.example.betpilot.helpers.helpers.logw
import com.example.betpilot.helpers.helpers.mainScope
import com.example.betpilot.helpers.helpers.traceCatching
import com.example.betpilot.khatu.ENABLE_BET_BOOK
import com.example.betpilot.khatu.khatuMatchBetBookJob
import com.example.betpilot.state.PREF_APP_TOKEN
import com.example.betpilot.state.PREF_WEBSITE_TOKEN
import com.example.pro.khatuApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

const val TAG = "BalanceEnquiry"

var ENABLE_BALANCE_ENQUIRY = true && ENABLE_PRO_MODE
    set(value) {
        if (!value) {
            balanceEnquiryJob?.cancel()
        }
        field = value
    }

val khatuBalance: MutableStateFlow<Double> = MutableStateFlow((0F).toDouble())
var balanceEnquiryJob: Job? = null

fun startBalanceJob() {
    logDebug("startBalanceJob() called")
    if (!ENABLE_BALANCE_ENQUIRY) {
        return
    }
    balanceEnquiryJob?.cancel()

    balanceEnquiryJob = mainScope.launch(createNewDispatcher) {

        ProcessLifecycleOwner.get().repeatOnLifecycle(Lifecycle.State.STARTED) {

            while (true) {
                var atleastOnce = false
                traceCatching {
                    if (isActive) {

                        if (PREF_APP_TOKEN.value() == null) {
                            logDebug("ABORT! No App Token Found", tag = TAG)
                            return@traceCatching
                        }

                        if (PREF_WEBSITE_TOKEN.value() == null) {
                            logDebug("ABORT! No Website Token Found", tag = TAG)
                            return@traceCatching
                        }

//                        if (PREF_WEBSITE_USER_ID.value() == null) {
//                            log("ABORT! No Website Token Found")
//                            return@traceCatching
//                        }

                        val balance = khatuApi.balance().body()?.data?.free_chip!!

                        log("Emitting $balance from khatuBalance")

                        khatuBalance.emit(balance)

                        atleastOnce = true
                    }

                }

                if (atleastOnce) {
                    if (!ENABLE_INFINITE_BALANCE_LOOP) {
                        repeat(15) { logw("$it Balance Infinite Loop is not enabled") }
                        break
                    }
                }


                delay(BALANCE_ENQUIRY_GAP)
            }
        }
    }
}
