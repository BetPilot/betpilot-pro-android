package com.example.betpilot

import com.example.betpilot.helpers.sanitizedDomain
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

fun String.isWebsiteEnabled(): Boolean {
    return currentUser.jsonObject["perms"]
        ?.jsonObject?.get(this)
        ?.jsonObject?.get("enable")
        ?.jsonPrimitive?.boolean == true
}

fun String.isWebsiteValidityExpired(): Boolean {
    val expiry = currentUser.jsonObject["perms"]
        ?.jsonObject?.get(this)
        ?.jsonObject?.get("expiry")
        ?.jsonPrimitive?.content

    val expiryDate = Instant.parse(expiry)
    val now = Instant.now()

    return now.isAfter(expiryDate)

}

