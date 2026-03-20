package com.example.betpilot.helpers.authenticated

import com.example.betpilot.models.BaseRes
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get


suspend fun HttpClient.verifyToken() =
    get("v2/verify-token").body<BaseRes<Nothing>>()