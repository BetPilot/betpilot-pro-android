package com.example.alpha

import com.example.alpha.helpers.decrypt1


val ALLOW_USB_DEBUGGING = BuildConfig.DEBUG

val ENABLE_LOGS = BuildConfig.DEBUG

val ENABLE_API_LOGS = BuildConfig.DEBUG

object Backend {
    const val k = "api.github.com"
    var URL = "5egjVfDycaXz5JXP72bLFSNG5b/wgyTR/Uc6U+/ZQ10=".decrypt1(k)
    const val PORT = 443
    const val TIME_OUT = 60_000
}
