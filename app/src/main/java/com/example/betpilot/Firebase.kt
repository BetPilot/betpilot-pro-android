package com.example.betpilot

import com.example.betpilot.helpers.sanitizedDomain
import com.example.betpilot.login.validity
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.time.Instant

val FRC get() = FirebaseRemoteConfig.getInstance()

operator fun FirebaseRemoteConfig.get(key: String) = getString(key)

val FirebaseRemoteConfig.frontendJsBaseUrl
    get() = getString("frontendJsBaseUrl").sanitizedDomain()

val FirebaseRemoteConfig.apiUrl
    get() = getString("apiUrl").sanitizedDomain()

val FirebaseRemoteConfig.isEnabled
    get() = getString("isEnabled").toBoolean()

val FirebaseRemoteConfig.latestApkUrl
    get() = getString("latestApkUrl")


val FirebaseRemoteConfig.websites
    get() = Json.parseToJsonElement(get("wss")).jsonObject.keys.toList()

fun String.isWebsiteEnabled()= currentUser.perms?.get(this)?.enable == true

fun String.isWebsiteValidityExpired() =
    currentUser.perms?.get(this)?.validity?.run { Instant.now().isAfter(this) } ?: true
