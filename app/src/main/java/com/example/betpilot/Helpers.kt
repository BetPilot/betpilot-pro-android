package com.example.betpilot

import android.app.Activity
import android.os.Bundle
import android.os.Parcelable
import android.provider.Settings
import android.widget.Toast
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import com.example.betpilot.helpers.traceCatching
import com.example.betpilot.login.User
import com.example.betpilot.utils.get
import com.example.betpilot.utils.toJsonElement
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.jsonObject
import java.io.Serializable
import java.net.URL

val myApp get() = traceCatching { MyApplication.INSTANCE }.getOrNull()

val Activity.myApp get() = application as MyApplication

val mySharedPrefs get() = traceCatching { myApp!!.sharedPreferences }.getOrNull()

val currentUser: User?
    get() = traceCatching {
        Gson().fromJson(
            mySharedPrefs!![PreferenceKeys.LOGIN_RESPONSE],
            User::class.java
        )
    }.getOrNull()

val isLoggedIn
    get() =
        traceCatching { mySharedPrefs!![PreferenceKeys.LOGIN_RESPONSE] != null }
            .getOrDefault(false)

val isPilot get() = currentUser?.role == "pilot"

const val TAG = "BetPilot"

@Deprecated("")
suspend fun api(url: String) = withContext(Dispatchers.IO) {
    traceCatching {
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


@Deprecated(replaceWith = ReplaceWith("mySharedPrefs"), message = "Don't use acronym, be verbose.")
val mySP get() = mySharedPrefs

@Deprecated(replaceWith = ReplaceWith("PreferenceKeys"), message = "Don't use acronym, be verbose.")
val PK get() = PreferenceKeys


@Composable
fun DarkPreview(
    content: @Composable () -> Unit
) {
    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(content = content)
    }
}