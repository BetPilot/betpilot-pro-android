package com.example.alpha.data

sealed class MyException(t: Throwable) : RuntimeException(t) {
    init {
        t.printStackTrace()
    }
}