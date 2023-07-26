package com.example.betpilot.data

import com.google.gson.annotations.SerializedName

data class LoginPayload(
    @SerializedName("username")
    val username: String,

    @SerializedName("password")
    val password: String
)
