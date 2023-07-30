package com.example.pro.khatu.models

data class PlaceMarketBetPayload(
    val is_back: String,
    val marketName: String,
    val market_id: String,
    val match_id: String,
    val odds: Double,
    val selection_id: String,
    var stack: Int,
    var user_id: Int
)