package com.example.myapplication.data

import com.google.gson.annotations.SerializedName

class LoginResponse(
    @SerializedName("token")
    val token: String? = null
) : BaseResponse()

open class BaseResponse(
    @SerializedName("error")
    val error: String? = null
)
