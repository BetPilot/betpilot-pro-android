package com.example.betpilot.ui.login

import com.example.betpilot.data.model.Room

/**
 * User details post authentication that is exposed to the UI
 */
data class RoomUI(
    val room: String,
    val sites: List<String>,
    val allowedSites: List<String>,
    val ignorePatterns: List<String>,
    val scriptEndpoint: String,
    val isAdmin: Boolean
)

fun Room.toRoomUI() = RoomUI(
    room = room,
    sites = sites,
    allowedSites = allowedSites,
    ignorePatterns = ignorePatterns,
    scriptEndpoint = script,
    isAdmin = isAdmin
)
