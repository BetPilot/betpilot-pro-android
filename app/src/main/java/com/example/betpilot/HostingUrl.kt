package com.example.betpilot


const val FIREBASE_RC_KEY_FRONTEND_JS_BASE_URL = "frontendJsBaseUrl"

private val firebaseHostingUrl
    get() = FIREBASE_RC_KEY_FRONTEND_JS_BASE_URL.fromFirebase()


private val hostingUrl: String
    get() {
        return if (firebaseHostingUrl.endsWith('/').not())
            "$firebaseHostingUrl/"
        else
            firebaseHostingUrl
    }


fun getFrontendJsBaseUrl(isDevMode: Boolean): String {
    return if (isDevMode) hostingUrl + "dev/" else hostingUrl
}

