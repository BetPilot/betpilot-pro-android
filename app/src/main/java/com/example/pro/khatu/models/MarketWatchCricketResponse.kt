package com.example.pro.khatu.models

data class MarketWatchCricketResponse(
    val `data`: List<DataX>,
    val errors: String,
    val message: String,
    val status: Boolean
)