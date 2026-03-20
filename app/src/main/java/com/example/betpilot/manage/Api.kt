package com.example.betpilot.manage

import com.example.betpilot.login.WebsitePermission
import com.example.betpilot.models.BaseRes
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody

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

suspend fun HttpClient.updateUser(
    id: String,
    role: String? = null,
    enable: Boolean? = null,
    password: String? = null,
    room: String? = null,
    perms: Map<String, WebsitePermission>? = null,
    token: String? = null
) =
    post("v2/users/update") {
        setBody(
            mutableMapOf<String, Any>("_id" to id).apply {
                role?.let { put("role", it) }
                enable?.let { put("enable", it) }
                password?.let { put("password", it) }
                room?.let { put("room", it) }
                perms?.let { put("perms", it) }
                token?.let { put("token", it) }
            }
        )
    }.body<BaseRes<Nothing>>()

suspend fun HttpClient.addUser(
    id: String,
    role: String,
    room: String? = null,
    perms: Map<String, WebsitePermission>? = null,
    password: String? = null
) =
    post("v2/users/add") {
        setBody(
            mutableMapOf<String, Any>("_id" to id, "role" to role).apply {
                put("enable", true)
                room?.let { put("room", it) }
                perms?.let { put("perms", it) }
                password?.let { put("password", it) }
            }
        )
    }.body<BaseRes<Nothing>>()
