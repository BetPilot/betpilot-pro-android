package com.example.myapplication.helpers

import android.util.Log
import com.example.myapplication.ENABLE_LOGS

object MLog {
    private const val TAG = "MLog"

    fun d(tag: String? = TAG, message: String?) {
        if (ENABLE_LOGS)
            Log.d(tag, message.toString())
    }

    fun e(tag: String?, message: String?) {
        if (ENABLE_LOGS)
            Log.e(tag, message.toString())
    }

    fun printStackTrace() {
        RuntimeException().printStackTrace()
    }
}