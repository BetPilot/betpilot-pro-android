package com.example.betpilot.utils

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

fun String.toJsonElement() = Json.parseToJsonElement(this)

operator fun JsonElement.get(key: String) = jsonObject[key]?.jsonPrimitive?.content

fun JsonElement.int(key: String) = jsonObject[key]?.jsonPrimitive?.int
