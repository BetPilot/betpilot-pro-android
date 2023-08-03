package com.example.pro.khatu.models

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class PlaceMarketBetPayload(

    @SerializedName("is_back")
    val is_back: String,

    @SerializedName("marketName")
    val marketName: String,

    @SerializedName("market_id")
    val market_id: String,

    @SerializedName("match_id")
    val match_id: String,

    @SerializedName("odds")
    var odds: Double,

    @SerializedName("selection_id")
    val selection_id: String,

    @SerializedName("stack")
    var stack: Int,

    @SerializedName("user_id")
    var user_id: Int
)