package com.example.betpilot.helpers

import com.example.betpilot.BuildConfig

val isDebugMode = BuildConfig.DEBUG

val isDevMode = BuildConfig.FLAVOR.contains("dev")