package com.example.betpilot.models

import androidx.annotation.Keep
import com.example.betpilot.models.PlaceBetPayload
import com.example.betpilot.models.WSPayload
import com.example.betpilot.websocket.WS_ACTION_BET
import com.google.gson.annotations.SerializedName

@Keep
data class PlaceBetWSPayload(
    @SerializedName("betPlaceData")
    var betPlaceData : PlaceBetPayload? = null,

    @SerializedName("url")
    var url: String? =null,
): WSPayload(
    action = WS_ACTION_BET
)


