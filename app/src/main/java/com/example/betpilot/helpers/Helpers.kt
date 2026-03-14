package com.example.betpilot.helpers

import com.example.betpilot.myApp
import com.example.betpilot.utils.clearAll

@Deprecated("")
val prefsManager
    get() = myApp.prefsManager


@Deprecated(
    message = "Use persist()",
    ReplaceWith("value.persist(key)")
)
fun save(key: String, value: String?) = prefsManager.save(key, value)


fun getValueFromPrefs(key: String) = prefsManager.get(key)