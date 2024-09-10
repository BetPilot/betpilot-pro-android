package com.example.betpilot.helpers.webview

import com.example.betpilot.helpers.helpers.ld

data class Input(
    val url: String,
    val bookMarkStake: String,
    val fancyStake: String,
    val isAdmin: Boolean,
    val token: String,
    val socketUser: String,
    val room: String,
    val scriptEndpoint: String,
    val allowedSites: List<String>,
    val ignorePatterns: List<String>,
    val siteUsername: String,
    val sitePassword: String,
) {
    init {
        ld("NEW INSTANCE: ${toString()}")
    }
}