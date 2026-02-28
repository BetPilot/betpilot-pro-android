package com.example.betpilot.ui.login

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

