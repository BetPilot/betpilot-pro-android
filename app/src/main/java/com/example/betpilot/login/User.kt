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

    @SerializedName("createdAt")
    val createdAt: String?,

    @SerializedName("updatedAt")
    val updatedAt: String?,

    @SerializedName("integrityHash")
    val integrityHash: String?,

    @SerializedName("createdBy")
    val createdBy: String?,

    @SerializedName("updatedBy")
    val updatedBy: String?,

    @SerializedName("isTampered")
    val isTampered: Boolean?
)

val User.username: String get() = id

fun User.isSuperUser() = role === "superuser"

fun String?.toInstant() = traceCatching { Instant.parse(this) }.getOrNull()

fun User.isLoggedIn() = !token.isNullOrEmpty()

fun User.hasManagerPower() = role in listOf("superuser", "manager")

fun User.isBettingUser() = role in listOf("child", "passenger", "admin", "pilot")

fun User.isChild() = role in listOf("child", "passenger")

fun User.isAdmin() = role in listOf("admin", "pilot")