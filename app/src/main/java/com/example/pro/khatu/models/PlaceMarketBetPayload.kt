package com.example.pro.khatu.models

data class PlaceMarketBetPayload(
    val is_back: String,
    val marketName: String,
    val market_id: String,
    val match_id: String,
    val odds: Double,
    val selection_id: String,
    val stack: Int,
    val user_id: Int
)