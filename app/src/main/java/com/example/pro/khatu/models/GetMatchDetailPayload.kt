package com.example.pro.khatu.models

import com.example.pro.khatu.Prefs
import com.example.pro.khatu.prefs

data class GetMatchDetailPayload(
    val is_show_100_percent: Int = 0,
    val match_id: String,
    val user_id: Int = Prefs.USER_ID.prefs()?.toInt()!!,
    val user_type_id: Int = Prefs.USER_TYPE_ID.prefs()?.toIntOrNull()!!
)