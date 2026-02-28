package com.example.betpilot

import com.example.betpilot.helpers.helpers.ENABLE_LOGS
import com.example.betpilot.helpers.helpers._logPlatform
import com.example.betpilot.helpers.helpers.ld
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.ktx.remoteConfig


const val ENABLE_WV_CLIENT_LOGS = false
const val ENABLE_SCRIPT_INJECTION = true
const val ENABLE_SERVICE_WORKER_BLOCKER = true

val alphaWebsiteRegex get() = "alphaWebsiteRegex".fromFirebase().toRegex()
val betaWebsiteRegex get() = "betaWebsiteRegex".fromFirebase().toRegex()

const val DEV_MODE_CLICKER_THRESHOLD = 5

fun setConfiguration(){
    _logPlatform("setConfiguration() called")


    ENABLE_LOGS = BuildConfig.DEBUG


    Firebase.remoteConfig.setDefaultsAsync(R.xml.remote_config_defaults)
}


val isDebugMode = BuildConfig.DEBUG

const val ROLE_PASSENGER = "passenger"
const val ROLE_PILOT = "pilot"

val ENABLE_FILL_LOGIN_DETAILS = isDebugMode
val ENABLE_INITIATE_LOGIN = false

const val LOGIN_DETAILS_USERNAME = "TestPilot"
const val LOGIN_DETAILS_PASSWORD = "12345"

val JS_LOG_TAG : String = "JSButtonPro"

val ENABLE_API_LOGS = BuildConfig.DEBUG

const val FIREBASE_RC_KEY_ENABLED = "isEnabled"

val firebaseIsEnabled: Boolean
    get() = FIREBASE_RC_KEY_ENABLED.boolFromFirebase()

//val firebaseIsEnabled: Boolean
//    get() {
//        logDebug("firebaseIsEnabled called")
//        val result = Firebase.remoteConfig.getBoolean(FIREBASE_RC_KEY_ENABLED)
//        logDebug("firebaseIsEnabled: returned: $result")
//        return result
//    }


fun getStringFromFirebase(key: String): String {
    ld("getStringFromFirebase() called with: key = $key")
    val result = Firebase.remoteConfig.getString(key)
    ld("getStringFromFirebase() returned: $result")
    return result
}

fun getBooleanFromFirebase(key: String): Boolean {
    ld("getStringFromFirebase() called with: key = $key")
    val result = Firebase.remoteConfig.getBoolean(key)
    ld("getStringFromFirebase() returned: $result")
    return result
}

fun String.boolFromFirebase() = getBooleanFromFirebase(this)
fun String.fromFirebase() = getStringFromFirebase(this)

object Backend {
    const val k = "api.github.com"
    const val PORT = 443
    const val TIME_OUT = 60_000
}
