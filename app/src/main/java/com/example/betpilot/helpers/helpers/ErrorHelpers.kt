package com.example.betpilot.helpers.helpers

import com.example.betpilot.BuildConfig
import com.google.firebase.crashlytics.FirebaseCrashlytics
import java.lang.RuntimeException


var ENABLE_TRACECATCHING = true
var ENABLE_TRACECATCHING_REPORTING = !BuildConfig.DEBUG


/**
 * This block automatically catches all throwables in supplied block.
 * It also prints the stack trace of throwable when occured
 *
 * @see ENABLE_TRACECATCHING
 * @author ishaan.kumar@tothenew.com
 */
inline fun <T, R> T.traceCatching(block : T.() -> R) : Result<R> {
    return try {
        Result.success(block())
    } catch (e : Throwable) {
        if (ENABLE_TRACECATCHING)
            e.printStackTrace()

        if (ENABLE_TRACECATCHING_REPORTING) {
            FirebaseCrashlytics.getInstance().recordException(e)
        }
        Result.failure(e)
    }
}

inline fun <R> traceCatching(block : () -> R) : Result<R> {
    return try {
        Result.success(block())
    } catch (e : Throwable) {
        if (ENABLE_TRACECATCHING)
            e.printStackTrace()

        if (ENABLE_TRACECATCHING_REPORTING) {
            FirebaseCrashlytics.getInstance().recordException(e)
        }
        Result.failure(e)
    }
}

open class MyAppException(exMessage : String) : RuntimeException(exMessage) {
    init {
        if(ENABLE_LOGS){
            this.printStackTrace()
        }
    }
}

