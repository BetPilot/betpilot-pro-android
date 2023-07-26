package com.example.betpilot.helpers.verbiages

import com.example.betpilot.helpers.enums.LogoutReason
import com.example.betpilot.helpers.enums.LogoutReason.*
import com.example.betpilot.helpers.verbiages.LogoutVerbiage.*

enum class LogoutVerbiage(val message: String) {
    ON_USER_REQUESTED_LOGOUT("Logout Successfully"),
    ON_SESSION_EXPIRED("Session Expired"),
    ON_DEVICE_VERIFICATION_FAILED("Unsupported Device")
}

val verbiageMatcher = mapOf(
    USER_REQUESTED to ON_USER_REQUESTED_LOGOUT,
    SESSION_EXPIRED to ON_SESSION_EXPIRED,
    DEVICE_VERIFICATION_FAILED to ON_DEVICE_VERIFICATION_FAILED
)

val LogoutReason.logoutVerbiage
    get() = verbiageMatcher[this]?.message