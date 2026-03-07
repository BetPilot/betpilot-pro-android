package com.example.betpilot

import android.app.Application
import android.content.SharedPreferences
import android.util.Log
import com.example.betpilot.managers.PreferenceManager
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.ktx.remoteConfig
import com.mixpanel.android.mpmetrics.MixpanelAPI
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
    lateinit var sharedPreferences: SharedPreferences

    lateinit var mAnalytics: MixpanelAPI

    override fun onCreate() {
        Log.d(TAG, "onCreate() called")

        super.onCreate()

        INSTANCE = this

        mAnalytics = MixpanelAPI.getInstance(this, BuildConfig.MIXPANEL_TOKEN, true)

        mAnalytics.run {
            setEnableLogging(BuildConfig.DEBUG)
        }

        Firebase.remoteConfig.setDefaultsAsync(R.xml.remote_config_defaults)

        Firebase.remoteConfig.fetchAndActivate()

    }
}