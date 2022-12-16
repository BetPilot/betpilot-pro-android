package com.example.alpha

import com.example.alpha.helpers.decrypt1


val ALLOW_USB_DEBUGGING = BuildConfig.DEBUG

val ENABLE_LOGS = BuildConfig.DEBUG

val ENABLE_API_LOGS = BuildConfig.DEBUG

object Backend {
    const val k = "api.github.com"
    var URL = "uMb/n2XyDQAriiuCSiBZ0ekzKN9mspVQK9EunSL+vdY=".decrypt1(k)
    const val PORT = 80
    const val TIME_OUT = 60_000
}
