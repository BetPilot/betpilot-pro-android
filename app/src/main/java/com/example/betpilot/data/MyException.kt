package com.example.betpilot.data

sealed class MyException(t: Throwable) : RuntimeException(t) {
    init {
        t.printStackTrace()
    }
}