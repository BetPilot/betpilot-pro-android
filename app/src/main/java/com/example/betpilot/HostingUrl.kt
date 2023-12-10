package com.example.betpilot


const val PROD_HOSTING_URL = "https://betpilot-79205.web.app/"
const val DEBUG_HOSTING_URL = "https://betpilot-79205.web.app/adev/"
val hostingUrl : String
    get(){
        return firebaseHostingUrl
//        if (BuildConfig.DEBUG) {
//            return DEBUG_HOSTING_URL
//        }
//        return PROD_HOSTING_URL
    }

const val FIREBASE_RC_KEY_FRONTEND_JS_BASE_URL = "frontendJsBaseUrl"
val firebaseHostingUrl
    get() = FIREBASE_RC_KEY_FRONTEND_JS_BASE_URL.fromFirebase()

