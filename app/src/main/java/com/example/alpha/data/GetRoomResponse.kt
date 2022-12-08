package com.example.alpha.data

import com.google.gson.annotations.SerializedName

class GetRoomResponse : BaseResponse() {
    @SerializedName("roomName")
    val roomName: String? = null

    @SerializedName("sites")
    val sites: String? = null
}
