package com.example.betpilot.models

import com.google.gson.annotations.SerializedName

class BaseRes<T>(
    @SerializedName("status")
    val status: Int,

    @SerializedName("data")
    val data: T?,

    @SerializedName("message")
    val message: String?,
)