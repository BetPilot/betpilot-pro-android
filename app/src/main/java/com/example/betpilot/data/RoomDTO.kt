package com.example.betpilot.data

import com.example.betpilot.data.model.Room
import com.example.betpilot.data.model.toRoom
import com.google.gson.annotations.SerializedName

class RoomDTO(
    @SerializedName("roomName")
    val roomName: String,

    @SerializedName("sites")
    val sites: String,

    @SerializedName("allowedsites")
    val allowedSites: String,

    @SerializedName("isAdmin")
    val isAdmin: Boolean,

    @SerializedName("scripturl")
    val scriptEndpoint: String,

    @SerializedName("ignorePatterns")
    val IgnorePatterns: String,

) : BaseResponse()

fun RoomDTO.validate(): Result<Room> {
    if (roomName.isBlank()) return Result.failure(RoomNameNotFoundException())
    if (scriptEndpoint.isBlank()) return Result.failure(ScriptNotFoundException())

    return Result.success(toRoom())
}
