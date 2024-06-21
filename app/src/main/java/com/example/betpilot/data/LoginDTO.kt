package com.example.betpilot.data

import com.example.betpilot.data.model.LoggedInUser
import com.google.gson.annotations.SerializedName


class BaseRes<T>(
    @SerializedName("status")
    val status: Int,

    @SerializedName("data")
    val data: T?,

    @SerializedName("message")
    val message: String?,
)
class LoginDTO(

    @SerializedName("_id")
    val username: String,

    @SerializedName("token")
    val token: String,

    @SerializedName("role")
    val role: String,

    @SerializedName("pilots")
    val pilots: String,

)


fun LoginDTO.validate(username: String): Result<LoggedInUser> {
//    if (token.isBlank()) return Result.failure(TokenNotFoundException())
//    return Result.success(LoggedInUser(username, token))
    return Result.success(LoggedInUser(username, ""))
}