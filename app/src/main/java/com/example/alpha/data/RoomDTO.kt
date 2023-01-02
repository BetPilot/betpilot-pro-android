package com.example.alpha.data

import com.example.alpha.data.model.Room
import com.example.alpha.data.model.toRoom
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
) : BaseResponse()

fun RoomDTO.validate(): Result<Room> {
    if(roomName.isBlank()) return Result.failure(RoomNameNotFoundException())
//    sites.split(",")
//    allowedSites.split(",")

    return Result.success(toRoom())
}
