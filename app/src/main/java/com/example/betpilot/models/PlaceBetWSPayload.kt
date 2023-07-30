package com.example.betpilot.models

import com.example.betpilot.models.PlaceBetPayload
import com.example.betpilot.models.WSPayload

data class PlaceBetWSPayload(
    val betPlaceData : PlaceBetPayload,
    val url: String,
): WSPayload(
    action = "bet-place-kr-de"
)


