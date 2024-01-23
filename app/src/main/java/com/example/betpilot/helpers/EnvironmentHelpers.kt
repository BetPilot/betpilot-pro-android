package com.example.betpilot.helpers

import com.example.betpilot.BuildConfig

val flavor = BuildConfig.FLAVOR

val isDebugMode = BuildConfig.DEBUG

val isDevMode = flavor.contains("dev")
val isStageMode = flavor.contains("stage")

val isChromeDebugEnabled = isDevMode or isStageMode