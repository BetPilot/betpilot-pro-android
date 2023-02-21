package com.example.alpha.managers

import com.example.alpha.helpers.MLog
import com.example.alpha.helpers.enums.LogoutReason
import com.example.alpha.helpers.enums.LogoutReason.SESSION_EXPIRED
import com.example.alpha.helpers.enums.LogoutReason.USER_REQUESTED
import com.example.alpha.helpers.showSToast
import com.example.alpha.helpers.verbiages.logoutVerbiage
import com.example.alpha.ui.login.LoggedInUserView
import com.example.alpha.ui.login.getLoggedInUserView
import com.example.alpha.ui.login.putLoggedInUserView
import javax.inject.Inject
import javax.inject.Singleton

typealias LogoutListener = (reason: LogoutReason) -> Unit
typealias LoginListener = () -> Unit

@Singleton
class SessionManager @Inject constructor(
    private val appManager: AppManager,
    private val preferenceManager: PreferenceManager
) {

    companion object {
        private const val TAG = "SessionManager"
    }

    private val logoutListeners = mutableListOf<LogoutListener>()
    private val loginListeners = mutableListOf<LoginListener>()

    fun addSessionRemovedListener(listener: LogoutListener) {
        logoutListeners.add(listener)
    }

    fun addSessionAddedListener(listener: LoginListener) {
        loginListeners.add(listener)
    }

    fun setCurrentSession(user: LoggedInUserView) {
        addSession(user)
    }

    fun addSession(user: LoggedInUserView) {
        MLog.d(TAG, "addSession() called with: user = $user")
        preferenceManager.sharedPreferences.putLoggedInUserView(user)
        loginListeners.forEach { it.invoke() }
    }

    fun removeSession(user: LoggedInUserView, reason: LogoutReason) {
        MLog.d(TAG, "removeSession() called with: user = $user")
        reason.logoutVerbiage?.let { appManager.context.showSToast(it) }

        preferenceManager.onLogout(reason)

        logoutListeners.forEach { it.invoke(reason) }
    }

    fun getCurrentSession(): LoggedInUserView? {
        return preferenceManager.sharedPreferences.getLoggedInUserView()
    }

    fun removeCurrentSession(reason: LogoutReason = USER_REQUESTED) {
        getCurrentSession()?.let { removeSession(it, reason) }
    }

    fun onTokenExpired() {
        removeCurrentSession(reason = SESSION_EXPIRED)
    }
}

