package com.example.betpilot.helpers

import com.example.betpilot.myApp
import com.example.betpilot.utils.clearAll

@Deprecated("")
val prefsManager
    get() = myApp.prefsManager

@Deprecated("")
fun clearPrefs() = prefsManager.sharedPreferences.clearAll()


fun saveUserName(s: String) {
    prefsManager.save("USERNAME", s)
}

fun getUserName() = prefsManager.get("USERNAME")

fun savePassword(s: String) {
    prefsManager.save("PASSWORD", s)
}

fun saveToken(s: String) {
    prefsManager.save("TOKEN", s)
}

object Keys {
    const val ROLE = "role"
    const val script = "script"
    const val pilot = "pilot"
    const val bookmarkStake = "bookmarkStake"
    const val fancyStake = "fancyStake"

}

fun saveRole(s: String) {
    prefsManager.save("role", s)
}


@Deprecated(
    message = "Use persist()",
    ReplaceWith("value.persist(key)")
)
fun save(key: String, value: String?) = prefsManager.save(key, value)


fun getValueFromPrefs(key: String) = prefsManager.get(key)

fun savePilot(s: String) {
    prefsManager.save("pilot", s)
}

fun getRole() = prefsManager.get(Keys.ROLE)
fun getPilot() = prefsManager.get(Keys.pilot)
fun getBookmarkStake() = prefsManager.get(Keys.bookmarkStake)
fun getFancyStake() = prefsManager.get(Keys.fancyStake)

fun getIsBoss() = prefsManager.get("IS_BOSS").toBoolean()


