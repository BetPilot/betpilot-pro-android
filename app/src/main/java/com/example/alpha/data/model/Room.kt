package com.example.alpha.data.model

import com.example.alpha.data.RoomDTO

/**
 * Data class that captures user information for logged in users retrieved from LoginRepository
 */
data class Room(
    val room: String,
    val sites: List<String>,
    val allowedSites: List<String>,
    val isAdmin: Boolean,
    val script: String
)

fun RoomDTO.toRoom(): Room {
    val sites = sites.split(",")
    val allowedSites = allowedSites.split(",")

    return Room(
        room = roomName,
        sites = sites,
        isAdmin = isAdmin,
        script = scriptEndpoint,
        allowedSites = allowedSites
    )
}