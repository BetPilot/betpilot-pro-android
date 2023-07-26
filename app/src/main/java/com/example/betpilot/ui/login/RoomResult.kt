package com.example.betpilot.ui.login

/**
 * Authentication result : success (user details) or error message.
 */
data class RoomResult(
    val success: RoomUI? = null,
    val error: String? = null
)