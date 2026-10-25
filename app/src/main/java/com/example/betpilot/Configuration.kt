package com.example.betpilot


val ENABLE_LOGS = BuildConfig.DEBUG

val ENABLE_WEBVIEW_LOGS = BuildConfig.DEBUG && ENABLE_LOGS
val ENABLE_API_LOGS = BuildConfig.DEBUG && ENABLE_LOGS

const val DEV_ROOM = "Test"
