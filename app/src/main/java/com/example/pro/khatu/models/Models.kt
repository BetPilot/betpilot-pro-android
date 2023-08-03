package com.example.pro.khatu.models

import com.example.betpilot.IN_PLAY_ONLY
import com.google.gson.annotations.SerializedName

data class MarketWatchCricketPayload(
    @SerializedName("sport_id")
    val sportId: String = "4",

    @SerializedName("is_cup")
    val is_cup: String = "0",

    @SerializedName("in_play_page")
    val in_play_page: Int = IN_PLAY_ONLY,
)