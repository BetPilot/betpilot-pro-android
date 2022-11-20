package com.example.myapplication.ui.login

/**
 * Authentication result : success (user details) or error message.
 */
data class RoomResult(
    val success: RoomView? = null,
    val error: Int? = null
)