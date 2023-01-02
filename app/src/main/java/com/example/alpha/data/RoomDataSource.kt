package com.example.alpha.data

import com.example.alpha.data.model.Room
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import javax.inject.Inject

class RoomDataSource @Inject constructor(private val client: HttpClient) {

    suspend fun getRoom(token: String): Result<Room> {
        val roomDto = try {
            client.get("v1/room/$token").body<RoomDTO>()
        } catch (e: Throwable) {
            return Result.failure(e)
        }

        return roomDto.validate()
    }

}


const val GENERIC_UI_ERROR = "Something went wrong"

fun Throwable.errorMessage(): String {
    return message ?: GENERIC_UI_ERROR
}

fun Throwable.uiMessage(): String {
    (this as? MyException)?.let {
        it.message ?: GENERIC_UI_ERROR
    }
    return GENERIC_UI_ERROR
}