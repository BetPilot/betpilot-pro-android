package com.example.betpilot

import com.google.firebase.remoteconfig.FirebaseRemoteConfig

val FirebaseRemoteConfig.frontendJsBaseUrl
    get() = if (BuildConfig.DEBUG) "https://dev-betpilot.web.app/"
    else getString("frontendJsBaseUrl")
        .removeSuffix("/") + "/"
