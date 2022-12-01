package com.example.alpha


object UsbDebugging {
    val ALLOW = BuildConfig.DEBUG
    const val TIMER = 4000L
}

val ENABLE_LOGS = BuildConfig.DEBUG

val ENABLE_API_LOGS = BuildConfig.DEBUG

object Backend {
    const val URL = "clicker-backend-application.herokuapp.com"
    const val PORT = 80
    const val TIME_OUT = 60_000
}
