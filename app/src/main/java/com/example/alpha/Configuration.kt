package com.example.alpha

import android.os.Build


const val ALLOW_USB_DEBUGGING = BuildConfig.DEBUG

const val ENABLE_LOGS = BuildConfig.DEBUG

val ENABLE_API_LOGS = BuildConfig.DEBUG

object Backend {
    const val URL = "clicker-backend-application.herokuapp.com"
    const val PORT = 80
    const val TIME_OUT = 60_000
}
