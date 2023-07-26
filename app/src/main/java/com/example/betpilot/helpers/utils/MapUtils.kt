@file:Suppress("unused")

package com.example.betpilot.utils

fun <T> Map<String, Any>.query(key: String) = get(key) as? T