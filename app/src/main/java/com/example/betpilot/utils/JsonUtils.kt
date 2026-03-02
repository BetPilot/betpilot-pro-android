package com.example.betpilot.utils

import com.google.gson.Gson
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

fun String.toJsonElement() = Json.parseToJsonElement(this)

fun Any?.stringify(): String = Gson().toJson(this)

fun JsonElement.string(key: String) = jsonObject[key]?.jsonPrimitive?.content!!

fun JsonElement.int(key: String) = jsonObject[key]?.jsonPrimitive?.int!!

fun JsonElement.bool(key: String) = jsonObject[key]?.jsonPrimitive?.boolean!!

