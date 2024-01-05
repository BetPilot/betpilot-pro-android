package com.example.betpilot.data

import com.example.betpilot.helpers.helpers.traceCatching
import com.example.pro.khatu.value
import com.example.betpilot.state.PREF_APP_TOKEN
import com.google.gson.annotations.SerializedName
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import javax.inject.Inject

/**
 * Class that handles authentication w/ login credentials and retrieves user information.
 */
class LoginDataSource @Inject constructor(private val client: HttpClient) {

    suspend fun login(username: String, password: String) = runCatching {
        client.get("login?username=$username&password=$password")
            .body<LoginDTO>()
            .validate(username).getOrThrow()
    }

    suspend fun loginNew(username: String, password: String) = traceCatching {
        client.get("login?username=$username&password=$password")
            .body<BaseRes<LoginDTO>>()
    }.getOrThrow()

    suspend fun configNew() = traceCatching {
        client.get("config?token=${PREF_APP_TOKEN.value()!!}")
            .body<BaseRes<Config>>()
    }.getOrNull()

    fun logout() {
        // TODO: revoke authentication
    }
}

data class Config(
    @SerializedName("script")
    val script: String,

    @SerializedName("sites")
    val sites: String,

    @SerializedName("role")
    val role: String,

    @SerializedName("username")
    val username: String,

    @Deprecated("Use pilots")
    @SerializedName("pilot")
    val pilot: String?,

    @SerializedName("pilots")
    val pilots: String?,
) {
    val isPilot: Boolean
        get() = role.equals("pilot", true)
}