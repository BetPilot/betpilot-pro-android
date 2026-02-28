package com.example.betpilot.ui.login

/**
 * User details post authentication that is exposed to the UI
 */
data class LoggedInUserView(
    val id: String,

    val token: String
    //... other data fields that may be accessible to the UI
)