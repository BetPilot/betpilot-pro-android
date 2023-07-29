package com.example.models

import com.example.pro.khatu.value
import com.example.state.PREF_APP_USERNAME
import java.util.Date

data class KhatuCricketAdapterItem(
    val matchName: String,
    val matchId: String,
)

data class WapisBhejPayload(

    val action: String = "wapis-bhej",

    val joBhejnaHai: Any?,
) : BasePayload()

open class BasePayload(
    val creationDate: Date = Date(),
    val creatorId: String = PREF_APP_USERNAME.value()!!,
)