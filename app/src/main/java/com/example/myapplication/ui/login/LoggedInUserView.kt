package com.example.myapplication.ui.login

import com.example.myapplication.data.model.LoggedInUser

/**
 * User details post authentication that is exposed to the UI
 */
data class LoggedInUserView(
    val id: String,

    val token: String
    //... other data fields that may be accessible to the UI
)

fun LoggedInUser.toLoggerInUserView() = LoggedInUserView(id, token)