package com.example.alpha.data

import com.example.alpha.data.model.Room
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import java.io.IOException
import javax.inject.Inject

class RoomDataSource @Inject constructor(private val client: HttpClient) {

    suspend fun getRoom(token: String): Result<Room> {
        return try {
            val response = client.get("v1/room/$token").body<GetRoomResponse>()
            Result.Success(Room(response.roomName!!, response.sites!!))
        } catch (e: Throwable) {
            Result.Error(IOException("Error logging in", e))
        }
    }

}