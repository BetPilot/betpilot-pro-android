package com.example.betpilot.utils

import android.content.SharedPreferences


operator fun SharedPreferences.get(key: String) =
    getString(key, null)

fun SharedPreferences.applyString(key: String, value: String?) =
    edit().putString(key, value).apply()

fun SharedPreferences.clear(key: String) =
    applyString(key, null)

fun SharedPreferences.clearAll() =
    edit().clear().apply()
