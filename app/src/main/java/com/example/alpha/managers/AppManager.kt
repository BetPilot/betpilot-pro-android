package com.example.alpha.managers

import com.example.alpha.helpers.enums.LogoutReason
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppManager @Inject constructor(
    private val preferenceManager: PreferenceManager
){


    fun onLogout(reason: LogoutReason) = run {
        preferenceManager.onLogout(reason)
    }
}