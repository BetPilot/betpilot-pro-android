package com.example.pro.khatu

import com.example.betpilot.helpers.getValueFromPrefs
import com.example.betpilot.helpers.prefsManager

fun String.clearPref() = prefsManager.clear(this)
fun String.value() = getValueFromPrefs(this)
fun String.valueI() = getValueFromPrefs(this)?.toInt()

fun String?.persist(key: String) = com.example.betpilot.helpers.save(key, this)
fun Int.persist(key: String) = toString().persist(key)
@Deprecated("")
fun Boolean.persist(key: String) = toString().persist(key)

@Deprecated(
    message = "Use persist()",
    ReplaceWith("s.persist(this)")
)
fun String.save(s: String) = com.example.betpilot.helpers.save(this, s)