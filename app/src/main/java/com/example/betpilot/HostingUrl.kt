package com.example.betpilot


const val PROD_HOSTING_URL = "https://betpilot-79205.web.app/"
const val DEBUG_HOSTING_URL = "https://betpilot-79205.web.app/adev/"
val hostingUrl : String
    get(){
        if (BuildConfig.DEBUG) {
            return DEBUG_HOSTING_URL
        }
        return PROD_HOSTING_URL
    }

