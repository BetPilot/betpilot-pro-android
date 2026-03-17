package com.example.betpilot.manage

import com.example.betpilot.models.BaseRes
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

suspend fun HttpClient.getUsers(
    page: Int = 1,
    limit: Int = 10,
    role: String? = null,
    enable: Boolean? = null,
    room: String? = null,
    id: String? = null
) =
    get("v2/users/all") {
        parameter("page", page)
        parameter("limit", limit)
        role?.let { if (it.isNotEmpty()) parameter("role", it) }
        enable?.let { parameter("enable", it) }
        room?.let { if (it.isNotEmpty()) parameter("room", it) }
        id?.let { if (it.isNotEmpty()) parameter("id", it) }
    }.body<BaseRes<UsersData>>()
