package com.example.betpilot.login

import com.google.gson.annotations.SerializedName
import java.time.Instant
import java.time.temporal.ChronoUnit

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


val WebsitePermission.validityLeftInDaysText: String
    get() = if(daysLeft < 0) "Expired" else "$daysLeft Days"

val WebsitePermission.daysLeft : Long
    get() = validity?.let { ChronoUnit.DAYS.between(Instant.now(), it) } ?: -1
