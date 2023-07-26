package com.example.pro.khatu.models

data class DataX(
    val IsTv: Boolean,
    val inplay: Boolean,
    val is_bookmaker_market: Boolean,
    val is_fancy: Boolean,
    val market_id: String,
    val match_date: String,
    val match_id: String,
    val match_name: String,
    val runner_json: List<RunnerJson>,
    val sport_id: String
)