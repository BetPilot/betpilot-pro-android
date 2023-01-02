package com.example.alpha.data

import arrow.core.valid
import com.example.alpha.data.model.LoggedInUser
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import java.io.IOException
import javax.inject.Inject

/**
 * Class that handles authentication w/ login credentials and retrieves user information.
 */
class LoginDataSource @Inject constructor(private val client: HttpClient) {

    suspend fun login(username: String, password: String): Result<LoggedInUser> {
        val loginDTO = try {
            client.post("v1/user/login") {
                setBody(LoginPayload(username, password))
            }.body<LoginDTO>()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        return loginDTO.validate(username)
    }

    fun logout() {
        // TODO: revoke authentication
    }
}