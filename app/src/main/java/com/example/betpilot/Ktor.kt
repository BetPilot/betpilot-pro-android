package com.example.betpilot

import com.example.betpilot.models.BaseRes
import com.example.betpilot.models.LoginRes
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

suspend fun HttpClient.login(username: String, password: String) =
    get("login?username=$username&password=$password")
        .body<BaseRes<LoginRes>>()

suspend fun HttpClient.config(token: String) =
    get("config?token=${token}")
        .body<BaseRes<Nothing>>()