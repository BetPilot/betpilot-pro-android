@file:Suppress("unused")

package com.example.betpilot

import com.example.models.PlaceBetWSPayload
import com.google.gson.Gson

fun Any?.toJson(): String = Gson().toJson(this)

fun String.toPlaceBetWSPayload(): PlaceBetWSPayload =
    Gson().fromJson(this, PlaceBetWSPayload::class.java)