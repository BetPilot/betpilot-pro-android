package com.example.betpilot

import android.provider.Settings
import android.widget.Toast
import com.example.betpilot.utils.get
import com.example.betpilot.utils.toJsonElement
import com.mixpanel.android.mpmetrics.MixpanelAPI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.jsonObject
import org.json.JSONObject
import java.net.URL


val mySP get() = mySharedPrefs

val mySharedPrefs get() = myApp.sharedPreferences

val PK get() = PreferenceKeys

val currentUser get() = mySP[PK.LOGIN_RESPONSE]!!.toJsonElement()

val isLoggedIn get() = mySP[PK.LOGIN_RESPONSE] != null

val isPilot get() = currentUser["role"] == "pilot"

const val TAG = "BetPilot"

suspend fun api(url: String) = withContext(Dispatchers.IO) {
    runCatching {
        val res = URL(url).readText()
        println("api() url: $url")
        println("api() returned: $res")
        res.toJsonElement().jsonObject
    }.getOrNull()
}


fun somethingIsWrong(
    errorCode: Int? = null,
    ui: Int = 1,
    pst: Boolean = false
) {
    println("somethingIsWrong called with errorCode: $errorCode, ui: $ui, pst: $pst")

    if (ui > 0) {
        val error =
            if (errorCode != null)
                "[E${errorCode}] Something went wrong."
            else "Something went wrong"


        Toast.makeText(myApp, error, ui - 1).show()
    }

    if (pst) {
        Exception().printStackTrace()
    }
}

val myApp get() = MyApplication.INSTANCE!!

fun MixpanelAPI.logEvent(eventName: String, bundle: Map<String, Any?>? = null) {
    track(
        eventName,
        bundle?.run {
            JSONObject().apply {
                bundle.forEach { (key, value) ->
                    if (value == null) {
                        put(key, "null")
                    } else {
                        put(key, value)
                    }
                }
            }
        }
    )

    if (BuildConfig.DEBUG) {
        flush()
    }
}


val MyApplication.isDeveloperOptionsEnabled
    get() = runCatching {
        Settings.Global.getInt(
            contentResolver,
            Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0
        ) != 0
    }.getOrNull()