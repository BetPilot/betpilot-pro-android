package com.example.alpha.data

import com.example.alpha.data.model.LoggedInUser
import com.google.gson.annotations.SerializedName


class BaseRes<T>(
    @SerializedName("status")
    val status: Int,

    @SerializedName("data")
    val data: T?,
)
class LoginDTO(
    @SerializedName("isBoss")
    val isBoss: Boolean,

    @SerializedName("boss")
    val boss: String,

    @SerializedName("username")
    val username: String,

)


fun LoginDTO.validate(username: String): Result<LoggedInUser> {
//    if (token.isBlank()) return Result.failure(TokenNotFoundException())
//    return Result.success(LoggedInUser(username, token))
    return Result.success(LoggedInUser(username, ""))
}