package com.example.pro.khatu.models

data class Data(
    val cricket_max_bet: Int,
    val cricket_min_bet: Int,
    val is_change_password: String,
    val is_telegram_enabled: String,
    val name: String,
    val parent_id: Int,
    val rate_difference: Int,
    val soccer_max_bet: Int,
    val soccer_min_bet: Int,
    val tennis_max_bet: Int,
    val tennis_min_bet: Int,
    val token: String,
    val user_id: Int,
    val user_name: String,
    val user_type_id: Int
)