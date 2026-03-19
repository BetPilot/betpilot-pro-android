package com.example.betpilot.helpers

import com.google.firebase.crashlytics.ktx.crashlytics
import com.google.firebase.ktx.Firebase

inline fun <R> traceCatching(block: () -> R) = runCatching {
    block.invoke()
}.onFailure {
    it.printStackTrace()
    Firebase.crashlytics.recordException(it)
}