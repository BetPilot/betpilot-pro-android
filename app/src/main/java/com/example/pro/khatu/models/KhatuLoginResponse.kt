package com.example.pro.khatu.models

data class KhatuLoginResponse(
    val `data`: Data,
    val errors: String,
    val message: String,
    val status: Boolean
)