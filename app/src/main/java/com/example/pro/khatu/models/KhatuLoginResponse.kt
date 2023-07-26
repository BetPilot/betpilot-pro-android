package com.example.pro.khatu.models

import com.google.gson.annotations.SerializedName

data class KhatuLoginResponse(
    val `data`: Data,
    val errors: String,
    val message: String,
    val status: Boolean
)

data class KhatuLoginPayload(
    @SerializedName("user_name")
    val username: String,
    val password: String,
    val type: String = "C"
)