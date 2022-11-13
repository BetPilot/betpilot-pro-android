package com.example.myapplication.constant

import com.example.myapplication.BuildConfig

val ENABLE_API_LOGS = BuildConfig.DEBUG

object Backend {
    const val URL = "https://clicker-backend-application.herokuapp.com/"
    const val PORT = 80
    const val TIME_OUT = 60_000
}