package com.example.pro.khatu.models

data class Market(
    val autotime: String,
    val cards: Any,
    val cardsTotal: Any,
    val is_bookmaker_market: String,
    val is_visible: String,
    val market_id: String,
    val market_start_time: String,
    val market_type: String,
    val max_bet_liability: Int,
    val max_market_liability: Int,
    val max_market_profit: Int,
    val max_stack: String,
    val min_stack: String,
    val name: String,
    val results: Any,
    val runner_json: List<RunnerJsonX>,
    val status: String,
    val super_admin_message: String,
    val tv_url: String
)