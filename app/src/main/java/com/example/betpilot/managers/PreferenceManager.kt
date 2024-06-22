@file:Suppress("unused")

package com.example.betpilot.managers

import android.content.SharedPreferences
import android.util.Log
import com.example.betpilot.helpers.helpers.log
import com.example.betpilot.helpers.enums.LogoutReason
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

    fun save(key: String, value: String?) {
        log("save() called with: key = $key, value = $value")
        editor.putString(key, value).commit()
    }

    fun get(s: String): String? {
        log("get() called with : $s")
        val result = sharedPreferences.getString(s, null)
        log("get: returning $result")
        return result
    }

    fun clear(key: String) {
        log("clear() called with : $key")
        editor.putString(key, null).commit()
    }
}

