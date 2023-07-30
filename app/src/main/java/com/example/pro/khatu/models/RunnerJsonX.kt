package com.example.pro.khatu.models

data class RunnerJsonX(
    val back: List<BackX>,
    val card: String,
    val lay: List<LayX>,
    val liability_type: String,
    val max_stack: Int,
    val min_stack: Int,
    val multiplyStackBy: Int,
    val name: String,
    val selection_id: String,
    val sort_name: String,
    val sort_priority: Int,
    val status: String,
    val win_loss: Double
)