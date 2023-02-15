@file:Suppress("unused")

package com.example.alpha

import com.google.gson.Gson

fun Any?.toJson(): String = Gson().toJson(this)