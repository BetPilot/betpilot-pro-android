package com.example.myapplication.data

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import java.io.IOException
import javax.inject.Inject

class RoomDataSource @Inject constructor(private val client: HttpClient) {

    suspend fun getRoom(token: String): Result<String> {
        return try {
            val response = client.get("v1/room/$token").body<GetRoomResponse>()
            Result.Success(response.roomName!!)
        } catch (e: Throwable) {
            Result.Error(IOException("Error logging in", e))
        }
    }

}