package com.example.betpilot

import com.example.betpilot.helpers.toUrl
import com.google.firebase.remoteconfig.FirebaseRemoteConfig

val FRC get() = FirebaseRemoteConfig.getInstance()

val FirebaseRemoteConfig.frontendJsBaseUrl
    get() = getString("frontendJsBaseUrl").toUrl()

val FirebaseRemoteConfig.apiUrl
    get() = getString("apiUrl").toUrl()
