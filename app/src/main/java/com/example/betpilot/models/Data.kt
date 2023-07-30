package com.example.betpilot.models

data class Data(
    val free_chip: Double,
    val id: Int,
    val liability: Double,
    val name: String,
    val parent_id: Int,
    val profit_loss: Double,
    val total_chip: Double,
    val user_name: String,
    val user_type_id: Int
)