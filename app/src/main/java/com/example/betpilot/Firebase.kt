package com.example.betpilot

import com.google.firebase.remoteconfig.FirebaseRemoteConfig

val FirebaseRemoteConfig.frontendJsBaseUrl
    get() = getString("frontendJsBaseUrl").removeSuffix("/") + "/"
