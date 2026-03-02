package com.example.betpilot

import android.app.Application
import android.content.SharedPreferences
import android.util.Log
import com.example.betpilot.managers.PreferenceManager
import com.example.betpilot.managers.SessionManager
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.ktx.remoteConfig
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class MyApplication : Application() {
    companion object {
        var INSTANCE: MyApplication? = null
    }

    @Inject
    lateinit var prefsManager: PreferenceManager

    @Inject
    lateinit var sessionManager: SessionManager

    @Inject
    lateinit var sharedPreferences: SharedPreferences

    override fun onCreate() {
        Log.d(TAG, "onCreate() called")

        super.onCreate()

        INSTANCE = this

        Firebase.remoteConfig.setDefaultsAsync(R.xml.remote_config_defaults)

        Firebase.remoteConfig.fetchAndActivate()

    }
}