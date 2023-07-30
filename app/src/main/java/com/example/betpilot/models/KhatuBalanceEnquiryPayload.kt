package com.example.betpilot.models

import com.example.pro.khatu.valueI
import com.example.betpilot.state.PREF_WEBSITE_USER_ID

data class KhatuBalanceEnquiryPayload(
    val id: Int = PREF_WEBSITE_USER_ID.valueI()!!
)