/*
 * Created by ishaan on 14/07/23, 5:01 pm
 * Copyright (c) 2023 . All rights reserved by Bally's Corporation.
 * Last modified 14/07/23, 5:01 pm
 */

package com.example.betpilot.helpers.helpers

import android.util.Log

var DEFAULT_LOG_TAG = "DEFAULT_TAG"

var ENABLE_LOGS = false
//    get() {
//        Log.d(DEFAULT_LOG_TAG, "returning ENABLE_LOGS: $field")
//        return field
//    }

fun Any.log(s: String, logIf: Boolean = true) {
    if(logIf){
        logIt(s, this::class.java.simpleName.toString())
    }
}

fun logIt(s : String, tag : String = DEFAULT_LOG_TAG) {
    if (ENABLE_LOGS) Log.i(DEFAULT_LOG_TAG, "[$tag] $s")
}

fun Any.logw(s: String) = logWarning(s, this::class.java.simpleName.toString())
fun Any.loge(s: String) = logError(s, this::class.java.simpleName.toString())

fun lst() = logst()
fun logst() = logStackTrace()

val Any.tag: String
    get() = this::class.java.simpleName

fun logStackTrace() {
    if (ENABLE_LOGS) {
        RuntimeException().printStackTrace()
    }
}

fun _log(msg: String, tag: String = DEFAULT_LOG_TAG) {
    if (ENABLE_LOGS) _logPlatform("[$tag] $msg", DEFAULT_LOG_TAG)
}

fun _logPlatform(msg: String, tag: String = DEFAULT_LOG_TAG) {
    Log.d(DEFAULT_LOG_TAG, "[$tag] $msg")
}
fun ld(msg: String, tag: String = DEFAULT_LOG_TAG) = logDebug(msg, tag = tag)
fun logDebug(msg: String, tag: String = DEFAULT_LOG_TAG) = _log(msg, tag = tag)

fun logWarning(s: String, tag: String = DEFAULT_LOG_TAG) = _logWarning(s, tag = tag)

fun logError(s: String, tag: String = DEFAULT_LOG_TAG) {
    _logError(s, tag = tag)
}

fun _logError(s: String, tag: String = DEFAULT_LOG_TAG) {
    if (ENABLE_LOGS) Log.e(DEFAULT_LOG_TAG, "[$tag] $s")

}

fun _logWarning(s: String, tag: String = DEFAULT_LOG_TAG) {
    if (ENABLE_LOGS) {
        Log.w(DEFAULT_LOG_TAG, "[$tag] $s")
    }
}
