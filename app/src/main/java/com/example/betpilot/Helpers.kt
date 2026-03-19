package com.example.betpilot

import android.os.Bundle
import android.os.Parcelable
import android.provider.Settings
import android.widget.Toast
import com.example.betpilot.login.User
import com.example.betpilot.utils.get
import com.example.betpilot.utils.toJsonElement
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.jsonObject
import java.io.Serializable
import java.net.URL


@Deprecated("")
val mySP get() = mySharedPrefs


@Deprecated("")
val mySharedPrefs get() = myApp.sharedPreferences

@Deprecated("")
val PK get() = PreferenceKeys

@Deprecated("")
val currentUser: User get() = Gson().fromJson(mySP[PK.LOGIN_RESPONSE], User::class.java)


val isLoggedIn get() = mySP[PK.LOGIN_RESPONSE] != null

val isPilot get() = currentUser.role == "pilot"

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

@Deprecated("")
val myApp get() = MyApplication.INSTANCE!!

val MyApplication.isDeveloperOptionsEnabled
    get() = runCatching {
        Settings.Global.getInt(
            contentResolver,
            Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0
        ) != 0
    }.getOrNull()

fun Map<String, Any?>.toBundle(): Bundle {
    val bundle = Bundle()
    for ((key, value) in this) {
        when (value) {
            is String -> bundle.putString(key, value)
            is Int -> bundle.putInt(key, value)
            is Boolean -> bundle.putBoolean(key, value)
            is Double -> bundle.putDouble(key, value)
            is Float -> bundle.putFloat(key, value)
            is Long -> bundle.putLong(key, value)
            is Bundle -> bundle.putBundle(key, value)
            is Parcelable -> bundle.putParcelable(key, value)
            is Serializable -> bundle.putSerializable(key, value)
            else -> {
                // Handle or log cases where the type isn't Bundle-compatible
            }
        }
    }
    return bundle
}