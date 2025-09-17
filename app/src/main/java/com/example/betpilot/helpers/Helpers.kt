package com.example.betpilot.helpers

import com.example.betpilot.MyApplication
import com.example.betpilot.helpers.utils.clearAll

val myApp = MyApplication.INSTANCE!!

val prefsManager
    get() = myApp.prefsManager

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

fun getToken(): String? {
    return prefsManager.get("TOKEN")
}


object Keys {
    const val SITES = "sites"
    const val TOKEN = "token"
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

@Deprecated(
    message = "Use persist()",
    ReplaceWith("value.persist(key)")
)
fun save(key: String, value: Int) = prefsManager.save(key, value.toString())

@Deprecated(
    message = "Use persist()",
    ReplaceWith("value.persist(key)")
)
fun save(key: String, value: Boolean) = prefsManager.save(key, value.toString())


fun getValueFromPrefs(key: String) = prefsManager.get(key)

//fun saveScript(s: String) {
//    prefsManager.save("script", s)
//}

fun saveSites(s: String) {
    prefsManager.save(Keys.SITES, s)
}

fun savePilot(s: String) {
    prefsManager.save("pilot", s)
}

fun saveBookmarkStake(s: String) = prefsManager.save(Keys.bookmarkStake, s)
fun saveFancyStake(s: String) = prefsManager.save(Keys.fancyStake, s)

fun getRole() = prefsManager.get(Keys.ROLE)
fun getScript() = prefsManager.get(Keys.script)
fun getPilot() = prefsManager.get(Keys.pilot)
fun getBookmarkStake() = prefsManager.get(Keys.bookmarkStake)
fun getFancyStake() = prefsManager.get(Keys.fancyStake)

fun getPassword() = prefsManager.get("PASSWORD")

fun saveBoss(s: String) {
    prefsManager.save("BOSS", s)
}

fun getBoss() = prefsManager.get("BOSS")

fun saveIsBoss(s: Boolean) = prefsManager.save("IS_BOSS", s.toString())

fun getIsBoss() = prefsManager.get("IS_BOSS").toBoolean()


