package com.example.alpha.helpers

import com.example.alpha.MyApplication
import com.example.alpha.helpers.utils.clearAll

val myApp = MyApplication.INSTANCE!!

val prefsManager
    get() = myApp.prefsManager

fun clearPrefs() = prefsManager.sharedPreferences.clearAll()


fun saveUserName(s: String){
    prefsManager.save("USERNAME", s)
}

fun getUserName() = prefsManager.get("USERNAME")

fun savePassword(s: String){
    prefsManager.save("PASSWORD", s)
}

fun getPassword() = prefsManager.get("PASSWORD")

fun saveBoss(s: String){
    prefsManager.save("BOSS", s)
}

fun getBoss() = prefsManager.get("BOSS")

fun saveIsBoss(s: Boolean) = prefsManager.save("IS_BOSS", s.toString())

fun getIsBoss() = prefsManager.get("IS_BOSS").toBoolean()


