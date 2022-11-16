package com.example.myapplication.helpers

import android.util.Log
import com.example.myapplication.BuildConfig

object MLog {
    private const val TAG = "MLog"

    fun d(tag: String? = TAG, message: String?) {
        if (!BuildConfig.DEBUG) return

        Log.d(tag, message.toString())
    }

    fun e(tag: String?, message: String?) {
        Log.e(tag, message.toString())
    }

    fun printStackTrace() {
        RuntimeException().printStackTrace()
    }
}