package com.example.betpilot.models.api

data class KhatuBetBookResponse(
    val `data`: List<Data>?,
    val errors: String,
    val message: String,
    val status: Boolean
)