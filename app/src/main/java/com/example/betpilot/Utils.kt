@file:Suppress("unused")

package com.example.betpilot

import com.google.gson.Gson

fun Any?.toJson(): String = Gson().toJson(this)
