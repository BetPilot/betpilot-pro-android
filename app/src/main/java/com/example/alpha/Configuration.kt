package com.example.alpha

import com.example.alpha.helpers.decrypt1


object UsbDebugging {
    val ALLOW = BuildConfig.DEBUG
    const val TIMER = 4000L
}

val ENABLE_LOGS = BuildConfig.DEBUG

val ENABLE_API_LOGS = BuildConfig.DEBUG

object Backend {
    const val k = "api.github.com"
    var URL = "gWW/4x4I+0vzha65NavJdzDfxitPOud0kxpzSxFt0m+5Yrv3xhTdhmRCywGve7Dd".decrypt1(k)
    const val PORT = 80
    const val TIME_OUT = 60_000
}
