package com.example.alpha.ui.login

import com.example.alpha.data.model.Room

/**
 * User details post authentication that is exposed to the UI
 */
data class RoomView(
    val room: String,
    val sites: String
)

fun Room.toRoomView() = RoomView(room, sites)
