package com.example.alpha

import android.app.Application
import com.example.alpha.managers.PreferenceManager
import com.example.alpha.managers.SessionManager
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class MyApplication : Application() {
    companion object{
        var INSTANCE : MyApplication? =null
    }

    @Inject
    lateinit var prefsManager: PreferenceManager

    @Inject
    lateinit var sessionManager: SessionManager

    override fun onCreate() {
        super.onCreate()
        INSTANCE = this
    }
}