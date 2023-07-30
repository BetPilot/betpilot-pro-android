package com.example.models

import com.example.betpilot.helpers.helpers.traceCatching
import com.example.betpilot.models.PlaceFancyBetPayload
import com.example.pro.khatu.Prefs
import com.example.pro.khatu.models.Fancy
import com.example.pro.khatu.models.PlaceMarketBetPayload
import com.example.pro.khatu.models.RunnerJsonX
import com.example.pro.khatu.value
import com.example.pro.khatu.valueI
import com.example.state.PREF_APP_USERNAME
import com.example.state.PREF_FANCY_AMOUNT
import com.example.state.PREF_MARKET_AMOUNT
import java.util.Date

data class KhatuCricketAdapterItem(
    val matchName: String,
    val matchId: String,
)

data class MyAdapterItem(
    val marketName: String? = null,
    val marketId: String? = null,
    val selectionId: String? = null,

    val name: String? = null,
    val back: String? = null,
    val lay: String? = null,

    val fancy: Fancy? = null,
    val odd: RunnerJsonX? = null
)

fun List<RunnerJsonX>.getOddsAdapterItemList(
    marketId: String,
    marketName: String,
): List<MyAdapterItem> {
    return mapNotNull {
        traceCatching {
            MyAdapterItem(
                marketId = marketId,
                marketName = marketName,
                back = it.back.firstOrNull()?.price!!,
                selectionId = it.selection_id,
                lay = it.lay.firstOrNull()?.price!!,
                name = it.name,
                odd = it
            )
        }.getOrNull()
    }
}

fun MyAdapterItem.toMarketPlaceBetPayload(isBack: Boolean) = PlaceMarketBetPayload(
    match_id = Prefs.MATCH_ID.value()!!,
    is_back = if (isBack) "1" else "0",
//                marketName = "Match Odds",
    marketName = this.marketName!!,
    odds = (if (isBack) this.back else this.lay)?.toDouble()!!,
    stack = PREF_MARKET_AMOUNT.valueI()!!,
    user_id = Prefs.USER_ID.value()?.toInt()!!,
    market_id = this.marketId!!,
    selection_id = this.selectionId!!
)

fun MyAdapterItem.toFancyBetPayload(isYes: Boolean) = PlaceFancyBetPayload(
    is_back = if (isYes) "1" else "0",
    stack = PREF_FANCY_AMOUNT.valueI()!!,
    fancy_id = this.fancy?.fancy_id!!,
    run = if (isYes) fancy.session_value_yes else fancy.session_value_no,
    size = if (isYes) fancy.session_size_yes else fancy.session_size_no,
)

data class WapisBhejWSPayload(
    val joBhejnaHai: Any?,
) : WSPayload(
    action =  "wapis-bhej"
)

class PlaceBetPayload(
    val oddBet: PlaceMarketBetPayload? = null,
    val fancyBet: PlaceFancyBetPayload? = null
)

data class SabkoBhejPayload(
    val data: String?
): WSPayload(
    action = "sab-ko-bhej"
)

data class PlaceBetWSPayload(
    val betPlaceData : PlaceBetPayload,
    val url: String,
): WSPayload(
    action = "bet-place-kr-de"
)


open class WSPayload(
    val action: String,
    val creationDate: Long = Date().time,
    val creatorId: String = PREF_APP_USERNAME.value()!!,
)