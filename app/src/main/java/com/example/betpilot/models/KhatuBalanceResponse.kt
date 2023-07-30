package com.example.betpilot.models

data class KhatuBalanceResponse(
    val `data`: Data,
    val errors: String,
    val message: String,
    val status: Boolean
)