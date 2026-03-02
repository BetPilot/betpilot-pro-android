package com.example.betpilot

import android.util.Log
import android.widget.Toast
import com.example.betpilot.utils.get
import com.example.betpilot.utils.toJsonElement
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.jsonObject
import java.net.URL


val mySP get() = mySharedPrefs

val mySharedPrefs get() = myApp.sharedPreferences

val PK get() = PreferenceKeys

val currentUser get() = mySP.get(PK.loginResponse)!!.toJsonElement().jsonObject

val isLoggedIn get() = mySP.get(PK.loginResponse) != null

const val TAG = "BetPilot"

suspend fun api(url: String) = withContext(Dispatchers.IO) {
    runCatching {
        Log.d(TAG, "api() called with url: $url")
        val res = URL(url).readText()
        Log.d(TAG, "api() returned: $res")
        res.toJsonElement().jsonObject
    }.getOrNull()
}


fun somethingIsWrong(
    errorCode: Int? = null,
    ui: Int = 1,
    pst: Boolean = false
) {
    Log.e(TAG, "somethingIsWrong() called")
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