package com.example.betpilot.login

import com.google.gson.annotations.SerializedName

data class DomainConfig(
    @SerializedName("dateAdded")
    val dateAdded: String? = null,

    @SerializedName("wssPath")
    val wssPath: String? = null,

    @SerializedName("minVersion")
    val minVersion: Int? = null,

    @SerializedName("urlIntercepts")
    val urlIntercepts: Map<String, String>? = null,

    @SerializedName("autoInject")
    val autoInject: Boolean? = null
)