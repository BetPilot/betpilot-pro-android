package com.example.betpilot

import com.example.betpilot.helpers.toUrl
import com.google.firebase.remoteconfig.FirebaseRemoteConfig

val FRC get() = FirebaseRemoteConfig.getInstance()

operator fun FirebaseRemoteConfig.get(key: String) = getString(key)

val FirebaseRemoteConfig.frontendJsBaseUrl
    get() = getString("frontendJsBaseUrl").toUrl()

val FirebaseRemoteConfig.apiUrl
    get() = getString("apiUrl").toUrl()

val FirebaseRemoteConfig.isEnabled
    get() = getString("isEnabled").toBoolean()

val FirebaseRemoteConfig.latestApkUrl
    get() = getString("latestApkUrl")
