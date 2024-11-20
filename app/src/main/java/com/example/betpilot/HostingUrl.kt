package com.example.betpilot


val hostingUrl: String
    get() {
        return if (firebaseHostingUrl.endsWith('/').not())
            "$firebaseHostingUrl/"
        else
            firebaseHostingUrl
    }

const val FIREBASE_RC_KEY_FRONTEND_JS_BASE_URL = "frontendJsBaseUrl"
val firebaseHostingUrl
    get() = FIREBASE_RC_KEY_FRONTEND_JS_BASE_URL.fromFirebase()

