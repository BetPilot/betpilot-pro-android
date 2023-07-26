package com.example.betpilot.ui.login

import android.content.SharedPreferences
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.betpilot.helpers.MLog
import com.example.betpilot.managers.PreferenceManager.Companion.Keys.LOGGED_IN_USER
import com.example.betpilot.managers.SessionManager
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(
    val sessionManager: SessionManager,
) : ViewModel() {

    companion object {
        private const val TAG = "UserViewModel"
    }

    private val _currentLoggedInUser = MutableLiveData<LoggedInUserView>()
    val currentLoggedInUser: LiveData<LoggedInUserView> = _currentLoggedInUser


    init {
        MLog.d(TAG, "init() called")
        refreshLoggedInUser()
        sessionManager.addSessionRemovedListener { refreshLoggedInUser() }
        sessionManager.addSessionAddedListener { refreshLoggedInUser() }
    }

    fun refreshLoggedInUser() {
        MLog.d(TAG, "refreshLoggedInUser() called")
        _currentLoggedInUser.postValue(sessionManager.getCurrentSession())
    }

}

fun <T> SharedPreferences.getObject(key: String?, cl: Class<T>) = key?.let {
    getString(key, null)?.let {
        if (it.isBlank()) return null
        Gson().fromJson(it, cl)
    }
}


fun SharedPreferences.getLoggedInUserView() =
    getObject(LOGGED_IN_USER, LoggedInUserView::class.java)

fun SharedPreferences.putLoggedInUserView(loggedInUserView: LoggedInUserView?) =
    putObject(LOGGED_IN_USER, loggedInUserView)

fun SharedPreferences.removeLoggedInUserView() =
    putObject(LOGGED_IN_USER, null)

fun SharedPreferences.onLogout() = removeLoggedInUserView()

fun SharedPreferences.putObject(key: String?, any: Any?) = key?.let {
    edit().putString(key, Gson().toJson(any)).apply()
}



