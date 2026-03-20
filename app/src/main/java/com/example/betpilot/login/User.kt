package com.example.betpilot.login

import com.example.betpilot.helpers.traceCatching
import com.google.gson.annotations.SerializedName
import java.time.Instant

data class User(
    @SerializedName("_id")
    val id: String,

    @SerializedName("enable")
    val enable: Boolean?,

    @SerializedName("role")
    val role: String,

    @SerializedName("token")
    val token: String?,

    @SerializedName("room")
    val room: String?,

    @SerializedName("perms")
    val perms: Map<String, WebsitePermission>?,

    @SerializedName("lastLogin")
    val lastLogin: String?,

    @SerializedName("updatedAt")
    val updatedAt: String?,

    @SerializedName("integrityHash")
    val integrityHash: String?,

    @SerializedName("updatedBy")
    val updatedBy: String?,

    @SerializedName("isTampered")
    val isTampered: Boolean?
)

val User.username: String get() = id

fun User.isSuperAdmin() = role === "superadmin"

fun String?.toInstant() = traceCatching { Instant.parse(this) }.getOrNull()

fun User.isLoggedIn() = !token.isNullOrEmpty()