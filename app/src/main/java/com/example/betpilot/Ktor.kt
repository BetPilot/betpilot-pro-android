package com.example.betpilot

import com.example.betpilot.models.BaseRes
import com.example.betpilot.models.LoginRes
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody

suspend fun HttpClient.login(username: String, password: String) =
    post("v2/login") {
        setBody(
            mapOf(
                "username" to username,
                "password" to password
            )
        )
    }.body<BaseRes<LoginRes>>()

suspend fun HttpClient.config(token: String) =
    get("config?token=${token}")
        .body<BaseRes<Nothing>>()