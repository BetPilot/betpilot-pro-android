package com.example.myapplication.data

import com.example.myapplication.data.model.LoggedInUser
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
        return try {
            val response = client.post("v1/user/login"){
                setBody(LoginPayload(username, password))
            }.body<LoginResponse>()
            Result.Success(LoggedInUser(username, response.token!!))
        } catch (e: Throwable) {
            Result.Error(IOException("Error logging in", e))
        }
    }

    suspend fun getRoom(token: String) : Result<String>{
        return try {
            val response = client.get("v1/room/$token").body<GetRoomResponse>()
            Result.Success(response.roomName!!)
        }catch (e: Throwable) {
            Result.Error(IOException("Error logging in", e))
        }
    }

    fun logout() {
        // TODO: revoke authentication
    }
}