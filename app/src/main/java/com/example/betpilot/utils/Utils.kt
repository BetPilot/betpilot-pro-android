package com.example.betpilot.utils

import com.example.betpilot.BuildConfig

fun debug(block: () -> Unit) {
    if (BuildConfig.DEBUG) {
        block.invoke()
    }
}