package com.example.alpha.managers

import com.example.alpha.helpers.enums.LogoutReason
import com.example.alpha.helpers.enums.LogoutReason.USER_REQUESTED
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppManager @Inject constructor(
    private val preferenceManager: PreferenceManager
){


    fun onLogout(reason: LogoutReason = USER_REQUESTED) = run {
        preferenceManager.onLogout(reason)
    }
}