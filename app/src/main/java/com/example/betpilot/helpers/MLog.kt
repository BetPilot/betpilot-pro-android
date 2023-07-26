package com.example.betpilot.helpers

import android.util.Log
import com.example.betpilot.ENABLE_LOGS
import com.example.betpilot.JS_LOG_TAG
import com.example.betpilot.LOG_TAG

object MLog {
    private const val TAG = "MLog"

    fun d(tag: String? = TAG, message: String?) {
        if (ENABLE_LOGS)
            Log.d(tag, message.toString())
    }

    fun e(tag: String?, message: String?) {
        if (ENABLE_LOGS)
            Log.e(tag, message.toString())
    }

    fun printStackTrace() {
        RuntimeException().printStackTrace()
    }
}

fun log(s: String) {
    if (ENABLE_LOGS) println("[$LOG_TAG] $s")
}

fun jslog(s: String?) {
    if (ENABLE_LOGS) {
        s?.let {
            if (it.startsWith(JS_LOG_TAG) or it. startsWith("Uncaught")) {
                println("[$JS_LOG_TAG] ${s.removePrefix(JS_LOG_TAG)}")
            }
        }
    }
}