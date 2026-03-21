package com.example.betpilot

import android.app.Application
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import com.example.betpilot.PreferenceKeys.LOGIN_RESPONSE
import com.example.betpilot.login.User
import com.example.betpilot.utils.get
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AuthenticatedViewModel @Inject constructor(
    application: Application,
    private val sharedPreferences: SharedPreferences
) : AndroidViewModel(application) {

    val currentUser: User by lazy {
        Gson().fromJson(sharedPreferences[LOGIN_RESPONSE], User::class.java)
    }
}