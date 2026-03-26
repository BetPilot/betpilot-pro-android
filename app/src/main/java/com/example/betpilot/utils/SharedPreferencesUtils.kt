package com.example.betpilot.utils

import android.content.SharedPreferences
import androidx.core.content.edit


operator fun SharedPreferences.get(key: String) =
    getString(key, null)

fun SharedPreferences.applyString(key: String, value: String?) =
    edit { putString(key, value) }

fun SharedPreferences.clearAll() =
    edit { clear() }
