package com.example.betpilot

import android.app.Application
import com.example.betpilot.helpers.helpers._logPlatform
import com.example.betpilot.khatu.startMarketBetBookJob
import com.example.betpilot.khatu.startWsPingJob
import com.example.betpilot.managers.PreferenceManager
import com.example.betpilot.managers.SessionManager
import com.example.betpilot.websocket.initiateWS
import com.example.pro.khatu.startBalanceJob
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

    override fun onCreate() {
        _logPlatform("onCreate() called")
        super.onCreate()
        INSTANCE = this


        setConfiguration()

//        initiateWS()

        startMarketBetBookJob()

        startBalanceJob()

        startWsPingJob()

    }
}