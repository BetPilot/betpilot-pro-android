package com.example.betpilot

import com.example.betpilot.helpers.helpers.ENABLE_LOGS
import com.example.betpilot.helpers.helpers._logPlatform
import com.example.betpilot.helpers.helpers.ld
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.ktx.remoteConfig


const val BETFAIR_APPKEY: String = "gBVsBoAsW0CI0oph"

const val ENABLE_WV_CLIENT_LOGS = false
const val ENABLE_SCRIPT_INJECTION = true
const val ENABLE_SERVICE_WORKER_BLOCKER = true

val alphaWebsiteRegex get() = "alphaWebsiteRegex".fromFirebase().toRegex()
val betaWebsiteRegex get() = "betaWebsiteRegex".fromFirebase().toRegex()

const val RECEIVE_WS_BETS_FOR_PASSENGERS_ONLY = true
const val RECEIVE_WS_FROM_OUR_PILOT_ONLY = true

const val IN_PLAY_ONLY = 1

fun setConfiguration(){
    _logPlatform("setConfiguration() called")


    ENABLE_LOGS = BuildConfig.DEBUG


    Firebase.remoteConfig.setDefaultsAsync(R.xml.remote_config_defaults)
}


const val ALLOW_USB_DEBUGGING = true

val isDebugMode = BuildConfig.DEBUG

const val ROLE_BUTTON_PASSENGER = "button-passenger"
const val ROLE_PASSENGER = "passenger"
const val ROLE_PILOT = "pilot"

val ENABLE_FILL_LOGIN_DETAILS = isDebugMode
val ENABLE_INITIATE_LOGIN = false

//const val LOGIN_DETAILS_USERNAME = "OldDemo1"
//const val LOGIN_DETAILS_PASSWORD = "707070"

//const val LOGIN_DETAILS_USERNAME = "OldDemo"
//const val LOGIN_DETAILS_PASSWORD = "123123"

//const val LOGIN_DETAILS_USERNAME = "TestPilot"
//const val LOGIN_DETAILS_PASSWORD = "12345"

const val LOGIN_DETAILS_USERNAME = "TestBetfairPassenger"
const val LOGIN_DETAILS_PASSWORD = "12345"



const val LOG_TAG = "ButtonPro"
val JS_LOG_TAG : String = "JSButtonPro"

val ENABLE_API_LOGS = BuildConfig.DEBUG

const val GET_MARKET_DETAIL_GAP = 500L

const val KHATU_BETBOOK_GAP: Long = 5000L

const val PING_INTERVAL: Long = 1000L

const val BALANCE_ENQUIRY_GAP = 10000L

//val ENABLE_INFINITE_MARKET_DETAIL_LOOP = !BuildConfig.DEBUG
val ENABLE_INFINITE_MARKET_DETAIL_LOOP = true
//val ENABLE_INFINITE_MARKET_DETAIL_LOOP = false

//val ENABLE_INFINITE_MATCH_BET_BOOK_LOOP = !BuildConfig.DEBUG
val ENABLE_INFINITE_MATCH_BET_BOOK_LOOP = true
//val ENABLE_INFINITE_MATCH_BET_BOOK_LOOP = false

//val ENABLE_INFINITE_BALANCE_LOOP = !BuildConfig.DEBUG
val ENABLE_INFINITE_BALANCE_LOOP = true
//val ENABLE_INFINITE_BALANCE_LOOP = false

//val ENABLE_INFINITE_BALANCE_LOOP = !BuildConfig.DEBUG
val ENABLE_INFINITE_PING = true
//val ENABLE_INFINITE_BALANCE_LOOP = false

const val BET_POPUP_LEFT_DIFF_1: Double = 0.05
const val BET_POPUP_LEFT_DIFF_2: Double = 0.1
const val BET_POPUP_LEFT_DIFF_3: Double = 0.2

const val BET_POPUP_RIGHT_DIFF_1: Double = 0.05
const val BET_POPUP_RIGHT_DIFF_2: Double = 0.1
const val BET_POPUP_RIGHT_DIFF_3: Double = 0.2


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


const val FIREBASE_RC_KEY_API_URL = "apiUrl"

val firebaseApiUrl: String
    get() = FIREBASE_RC_KEY_API_URL.fromFirebase()

//val firebaseApiUrl: String
//    get() {
//        logDebug("firebaseApiUrl called")
//        val result = Firebase.remoteConfig.getString(FIREBASE_RC_KEY_API_URL)
//        logDebug("firebaseApiUrl: returned: $result")
//        return result
//    }

const val FIREBASE_RC_KEY_WS_URL = "wsUrl"

val firebaseWsUrl: String
    get() = FIREBASE_RC_KEY_WS_URL.fromFirebase()
//    get() = getStringFromFirebase(FIREBASE_RC_KEY_WS_URL)

//val firebaseWsUrl: String
//    get() {
//        return getStringFromFirebase(FIREBASE_RC_KEY_WS_URL)
////        logDebug("firebaseWsUrl called")
////        val result = Firebase.remoteConfig.getString(FIREBASE_RC_KEY_WS_URL)
////        logDebug("firebaseWsUrl: returned: $result")
////        return result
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
//    var URL = "5egjVfDycaXz5JXP72bLFSNG5b/wgyTR/Uc6U+/ZQ10=".decrypt1(k)
//    var URL = "uat-betpilot-api.onrender.com"

//    var WS_URL = "wss://autobotx-dev-backend.onrender.com/"
    const val PORT = 443
    const val TIME_OUT = 60_000
}

object KhatuExch {
    var URL = "khatuexch.com/api"
    var URLR = "https://khatuexch.com/api/"
    const val PORT = 443
    const val TIME_OUT = 60_000
}
