package com.example.alpha

import android.app.Application
import com.example.alpha.managers.SessionManager
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class MyApplication : Application() {

    @Inject
    lateinit var sessionManager: SessionManager
}