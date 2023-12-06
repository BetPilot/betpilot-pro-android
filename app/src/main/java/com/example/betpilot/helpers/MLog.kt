package com.example.betpilot.helpers

import com.example.betpilot.JS_LOG_TAG
import com.example.betpilot.helpers.helpers.ENABLE_LOGS
import com.example.betpilot.helpers.helpers.log
import com.example.betpilot.helpers.helpers.loge
import com.example.betpilot.helpers.helpers.logst

@Deprecated("Use log() or logDebug()")
object MLog {
    private const val TAG = "MLog"

    @Deprecated("Use log() or logDebug()")
    fun d(tag: String? = TAG, message: String?) {
        if (message != null) {
            log(message)
        }
    }

    @Deprecated("Use loge or logDebug()")
    fun e(tag: String?, message: String?) {
        if (message != null) {
            loge(message)
        }
    }
    @Deprecated("Use lst()")
    fun printStackTrace() {
        logst()
    }
}

fun jslog(s: String?) {
    if (ENABLE_LOGS) {
        s?.let {
            if (it.startsWith(JS_LOG_TAG) or it.startsWith("Uncaught")) {
                println("[$JS_LOG_TAG] ${s.removePrefix(JS_LOG_TAG)}")
            }
        }
    }
}