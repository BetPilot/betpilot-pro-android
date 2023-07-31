package com.example.betpilot.models.api

import com.example.betpilot.state.PREF_MATCH_ID
import com.example.pro.khatu.value

data class KhatuBetBookPayload(
    val bet_type: String = "M",
    val match_id: String = PREF_MATCH_ID.value()!!
)