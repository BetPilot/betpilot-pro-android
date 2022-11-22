package com.example.myapplication.data.model

/**
 * Data class that captures user information for logged in users retrieved from LoginRepository
 */
data class Room(
    val room: String,
    val sites: String
)