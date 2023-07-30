package com.example.betpilot.helpers.helpers

import java.lang.RuntimeException
import java.net.SocketTimeoutException
import java.net.UnknownHostException


var ENABLE_TRACECATCHING = true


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
        Result.failure(e)
    }
}

class MyAppException(exMessage : String) : RuntimeException(exMessage) {
    init {
        if(ENABLE_LOGS){
            printStackTrace()
        }
    }
}

val Throwable?.isInternetException : Boolean
    get()  = (this is SocketTimeoutException) or (this is UnknownHostException)
    