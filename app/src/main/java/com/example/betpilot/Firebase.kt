package com.example.betpilot

import com.example.betpilot.helpers.sanitizedDomain
import com.example.betpilot.helpers.showSToast
import com.example.betpilot.helpers.traceCatching
import com.example.betpilot.login.validity
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import java.time.Instant

@Deprecated("", replaceWith = ReplaceWith("Firebase.remoteConfig"))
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

fun String.isWebsiteEnabled() = traceCatching {
    currentUser!!.perms!![this]!!.enable
}.getOrDefault(false)

fun String.isWebsiteValidityExpired() = traceCatching {
    if ((currentUser!!.room == DEV_ROOM)) {
        println(
            """
            Developer room [$DEV_ROOM] detected.
            Not checking validity
            Returning false for isWebsiteValidityExpired()
        """.trimIndent()
        )
        myApp.showSToast("SKIPPING VALIDITY CHECK")
        return false
    }


    Instant.now().isAfter(currentUser!!.perms!![this]!!.validity!!)
}.getOrDefault(true)
