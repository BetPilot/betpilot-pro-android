package com.example.betpilot.models.api

data class Data(
    val delete_status: String,
    val is_back: String,
    val is_matched: String,
    val match_id: String,
    val odds: Double,
    val selection_name: String,
    val stack: Int
)