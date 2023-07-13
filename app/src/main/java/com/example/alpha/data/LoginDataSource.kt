package com.example.alpha.data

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

    suspend fun loginNew(username: String, password: String): LoginDTO = runCatching {
        client.get("login?username=$username&password=$password")
            .body<LoginDTO>()
    }.getOrThrow()

    fun logout() {
        // TODO: revoke authentication
    }
}