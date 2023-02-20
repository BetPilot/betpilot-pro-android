package com.example.alpha.data.model

import com.example.alpha.data.RoomDTO
import com.example.alpha.helpers.parseIgnorePatterns

/**
 * Data class that captures user information for logged in users retrieved from LoginRepository
 */
data class Room(
    val room: String,
    val sites: List<String>,
    val allowedSites: List<String>,
    val isAdmin: Boolean,
    val script: String,
    val ignorePatterns: List<String>
)

fun RoomDTO.toRoom(): Room {
    val sites = sites.split(",")
        .map {
            it.trim()
            .removePrefix("https://")
            .removePrefix("http://")
        }
        .filter { it.isNotBlank() }
    val allowedSites = allowedSites.split(",")
    val ignorePatterns = parseIgnorePatterns(IgnorePatterns)

    return Room(
        room = roomName,
        sites = sites,
        isAdmin = isAdmin,
        script = scriptEndpoint,
        allowedSites = allowedSites,
        ignorePatterns = ignorePatterns
    )
}