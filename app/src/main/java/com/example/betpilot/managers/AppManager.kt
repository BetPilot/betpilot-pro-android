@file:Suppress("unused")

package com.example.betpilot.managers

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppManager @Inject constructor(
    @ApplicationContext val context: Context,
) {
    var devMode = false
        private set

    fun setDevMode(bool: Boolean) {
        devMode = bool
    }
}