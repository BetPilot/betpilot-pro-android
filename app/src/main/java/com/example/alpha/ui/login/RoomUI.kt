package com.example.alpha.ui.login

import com.example.alpha.data.model.Room

/**
 * User details post authentication that is exposed to the UI
 */
data class RoomUI(
    val room: String,
    val sites: List<String>,
    val allowedSites: List<String>,
    val scriptEndpoint: String,
    val isAdmin: Boolean
)

fun Room.toRoomUI() = RoomUI(
    room = room,
    sites = sites,
    allowedSites = allowedSites,
    scriptEndpoint = script,
    isAdmin = isAdmin
)
