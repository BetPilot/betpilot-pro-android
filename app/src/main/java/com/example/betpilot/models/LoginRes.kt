package com.example.betpilot.models

import com.google.gson.annotations.SerializedName
import java.time.Instant


class LoginRes(

    @SerializedName("_id")
    val username: String,

    @SerializedName("token")
    val token: String,

    @SerializedName("room")
    val room: String,

    @SerializedName("role")
    val role: String,

    @SerializedName("enable")
    val enable: Boolean,

    @SerializedName("perms")
    val perms: Map<String, WebsitePermission>,
)

class WebsitePermission(
    @SerializedName("enable")
    val enable: Boolean,


    @SerializedName("matchOdds")
    val matchOdds: Boolean,


    @SerializedName("bookmaker")
    val bookmaker: Boolean,


    @SerializedName("fancy")
    val fancy: Boolean,


    @SerializedName("expiry")
    val expiry: String
)

val WebsitePermission.validity
    get() = Instant.parse(expiry)