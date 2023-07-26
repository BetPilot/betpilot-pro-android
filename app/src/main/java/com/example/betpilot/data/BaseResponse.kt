package com.example.betpilot.data

import com.google.gson.annotations.SerializedName

open class BaseResponse {
    @SerializedName("error")
    val error: String? = null

    @SerializedName("success")
    val success: Boolean? = null

    @SerializedName("message")
    val message: String? = null

    @SerializedName("status")
    val status: Int? = null
}