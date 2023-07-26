package com.example.betpilot.helpers.utils

import android.content.SharedPreferences

fun SharedPreferences.clearAll() = edit().clear().apply()

fun SharedPreferences.get(key: String) = getString(key, null)

fun SharedPreferences.Editor.apply(key: String, value: String) =
    putString(key, value).apply()