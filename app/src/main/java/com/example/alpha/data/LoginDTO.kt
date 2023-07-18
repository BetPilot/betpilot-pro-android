package com.example.alpha.data

import com.example.alpha.data.model.LoggedInUser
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

)


fun LoginDTO.validate(username: String): Result<LoggedInUser> {
//    if (token.isBlank()) return Result.failure(TokenNotFoundException())
//    return Result.success(LoggedInUser(username, token))
    return Result.success(LoggedInUser(username, ""))
}