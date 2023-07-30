package com.example.betpilot.models


data class PlaceFancyBetPayload(

    val fancy_id: String,

    val is_back: String,

    val run: Int,

    val size: Int,

    var stack : Int,
)