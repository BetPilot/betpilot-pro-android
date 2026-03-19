package com.example.betpilot.login

import com.google.gson.annotations.SerializedName
import java.time.Instant

data class WebsitePermission(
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

val WebsitePermission.validity: Instant?
    get() = runCatching { Instant.parse(expiry) }.getOrNull()