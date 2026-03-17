package com.example.betpilot

import com.example.betpilot.login.User
import com.example.betpilot.manage.UsersData
import com.example.betpilot.models.BaseRes
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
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
    }.body<BaseRes<User>>()

suspend fun HttpClient.config(token: String) =
    get("config?token=${token}")
        .body<BaseRes<Nothing>>()

suspend fun HttpClient.getUsers(
    page: Int = 1,
    limit: Int = 10,
    role: String? = null,
    enable: Boolean? = null
) =
    get("v2/users/all") {
        parameter("page", page)
        parameter("limit", limit)
        role?.let { parameter("role", it) }
        enable?.let { parameter("enable", it) }
    }.body<BaseRes<UsersData>>()
