package com.example.betpilot

import android.content.SharedPreferences
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

var SharedPreferences.isFirstTime: Boolean
    get() = getString("ft", null).toBoolean()
    set(value) = applyString("ft", value.toString())

var SharedPreferences.loggedInUser: JsonElement?
    get() = runCatching {
        Json.parseToJsonElement(getString("loggedInUser", null)!!)
    }.getOrNull()
    set(value) = applyString("loggedInUser", value?.let { Json.encodeToString(it) })

fun SharedPreferences.applyString(key: String, value: String?) {
    edit().putString(key, value).apply()
}
