package com.example.myapplication.ui.login

import android.content.SharedPreferences
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

import com.example.myapplication.data.model.LoggedInUser
import com.example.myapplication.ui.login.SharedPreferencesConstants.LOGGED_IN_USER
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(private val prefs: SharedPreferences) :
    ViewModel() {

    private val prefsListener =
        SharedPreferences.OnSharedPreferenceChangeListener { _: SharedPreferences?, key: String? ->
            when (key) {
                LOGGED_IN_USER -> refreshLoggedInUser()
            }
        }


    private val _currentLoggedInUser = MutableLiveData<LoggedInUserView>()
    val currentLoggedInUser: LiveData<LoggedInUserView> = _currentLoggedInUser


    init {
        prefs.registerOnSharedPreferenceChangeListener(prefsListener)
        refreshLoggedInUser()
    }

    private fun refreshLoggedInUser() {
        _currentLoggedInUser.postValue(prefs.getLoggedInUserView())
    }

    fun saveLoggedInUser(user: LoggedInUserView?) {
        prefs.putLoggedInUserView(user)
    }

}

object SharedPreferencesConstants {
    const val LOGGED_IN_USER = "logged_in_user"
}


fun <T> SharedPreferences.getObject(key: String?, cl: Class<T>) = key?.let {
    getString(key, null)?.let {
        if (it.isBlank()) return null
        Gson().fromJson(it, cl)
    }
}

fun SharedPreferences.clearAll() = edit().clear().apply()

fun SharedPreferences.getLoggedInUserView() =
    getObject(LOGGED_IN_USER, LoggedInUserView::class.java)

fun SharedPreferences.putLoggedInUserView(loggedInUserView: LoggedInUserView?) =
    putObject(LOGGED_IN_USER, loggedInUserView)

fun SharedPreferences.removeLoggedInUserView() =
    putObject(LOGGED_IN_USER, null)

fun SharedPreferences.putObject(key: String?, any: Any?) = key?.let {
    edit().putString(key, Gson().toJson(any)).apply()
}



