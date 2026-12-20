package com.example.betpilot

import android.app.Application
import android.content.Intent
import android.content.SharedPreferences
import android.util.Log
import android.webkit.CookieManager
import android.webkit.WebStorage
import android.webkit.WebView
import com.example.betpilot.helpers.AppLoggedInActivity
import com.example.betpilot.login.LoginActivity
import com.example.betpilot.login.User
import com.example.betpilot.utils.applyString
import com.example.betpilot.utils.clearAll
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.ktx.remoteConfig
import com.google.gson.Gson
import com.mixpanel.android.mpmetrics.MixpanelAPI
import dagger.hilt.android.HiltAndroidApp
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import org.json.JSONObject

@HiltAndroidApp
class MyApplication : Application() {
    companion object {
        lateinit var INSTANCE: MyApplication
    }

    lateinit var sharedPreferences: SharedPreferences

    private lateinit var mixpanelApi: MixpanelAPI

    private lateinit var firebaseAnalytics: FirebaseAnalytics

    override fun onCreate() {
        Log.d(TAG, "onCreate() called")

        super.onCreate()

        sharedPreferences = getSharedPreferences("preferences", MODE_PRIVATE)

        mixpanelApi = MixpanelAPI.getInstance(this, BuildConfig.MIXPANEL_TOKEN, true)

        mixpanelApi.run { setEnableLogging(BuildConfig.DEBUG) }

        firebaseAnalytics = FirebaseAnalytics.getInstance(this)

        Firebase.remoteConfig.run {
            setDefaultsAsync(R.xml.remote_config_defaults)
            fetchAndActivate()
        }

        INSTANCE = this
    }

    fun logout(reason: String, activity: AppLoggedInActivity? = null) {

        event("Logout", mapOf("reason" to reason))

        sharedPreferences.clearAll()

        CookieManager.getInstance().removeAllCookies(null)
        CookieManager.getInstance().flush()

        WebStorage.getInstance().deleteAllData()

        WebView(this@MyApplication).apply {
            clearCache(true)
            clearHistory()
            clearFormData()
            destroy()
        }

        mixpanelApi.run {
            flush()
            reset()
        }

        activity?.run {
            startActivity(Intent(activity, LoginActivity::class.java))
            finish()
        }
    }

    fun event(eventName: String, params: Map<String, Any?>? = null) {
        mixpanelApi.track(eventName, params?.let { JSONObject(it) })

        firebaseAnalytics.logEvent(eventName.replace(" ", "_"), params?.toBundle())
    }

    fun login(loginRes: User) {

        event(
                "Login",
                mapOf(
                        "username" to loginRes.id,
                        "role" to loginRes.role,
                        "isDeveloperOptionsEnabled" to myApp?.isDeveloperOptionsEnabled
                )
        )

        sharedPreferences.applyString(PreferenceKeys.LOGIN_RESPONSE, Gson().toJson(loginRes))
        sharedPreferences.applyString(PreferenceKeys.LOGIN_TOKEN, loginRes.token)

        val id = loginRes.id
        val role = loginRes.role
        val room = loginRes.room
        val androidId: String =
                Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)

        mixpanelApi.run {
            flush()
            identify(id)

            registerSuperProperties(
                    JSONObject().apply {
                        put("username", id)
                        put("role", role)
                        put("room", room)
                        put(
                                "loginSince",
                                // 3:30:01.623 am, Sun, Mar 8, 2026
                                DateTimeFormatter.ofPattern("h:mm:ss.SSS a, E, MMM d, yyyy")
                                        .withZone(
                                                ZoneId.systemDefault()
                                        ) // Required because Instant doesn't have a timezone
                                        .withLocale(Locale.US)
                                        .format(Instant.now())
                        )
                        put("device_id", androidId)
                    }
            )

            people.set(
                    JSONObject().apply {
                        put("username", id)
                        put("role", role)
                        put("room", room)
                        put("device_id", androidId)
                    }
            )
        }

        firebaseAnalytics.run {
            setUserId(id)
            setUserProperty("role", role)
            setUserProperty("room", room)
        }
    }
}
