@file:Suppress("unused")

package com.example.betpilot.managers

import android.content.SharedPreferences
import android.util.Log
import com.ballyscorp.onboardingsdk.internal.helpers.log
import com.example.betpilot.helpers.enums.LogoutReason
import com.example.betpilot.helpers.getValueFromPrefs
import com.example.betpilot.helpers.utils.clearAll
import com.example.betpilot.managers.PreferenceManager.Companion.Keys.FIRST_TIME
import com.example.pro.khatu.value
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferenceManager @Inject constructor(
    val sharedPreferences: SharedPreferences,
) {

    private val editor: SharedPreferences.Editor = sharedPreferences.edit()

    companion object {
        private const val TAG = "PreferenceManager"
        const val FILE_NAME = "preferences"

        object Keys {
            const val FIRST_TIME = "ft"
            const val LOGGED_IN_USER = "logged_in_user"
        }

    }

    fun isFirstTime() = run {
        sharedPreferences.getBoolean(FIRST_TIME, true)
    }

    fun hasSeenFirstTimeJourney() = run {
        editor.putBoolean(FIRST_TIME, false).apply()
    }

    fun onLogout(reason: LogoutReason) {
        Log.d(TAG, "onLogout() called")
        sharedPreferences.clearAll()
    }

    fun save(s: String, s1: String) {
        editor.putString(s, s1).commit()
    }

    fun get(s: String): String? {
        log("get() called with : $s")
        val result = sharedPreferences.getString(s, null)
        log("get: returning $result")
        return result
    }
}

