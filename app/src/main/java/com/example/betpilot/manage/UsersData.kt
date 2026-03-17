package com.example.betpilot.manage

import com.example.betpilot.login.User
import com.google.gson.annotations.SerializedName

data class UsersData(
    @SerializedName("users")
    val users: List<User>,
    @SerializedName("pagination")
    val pagination: Pagination
)