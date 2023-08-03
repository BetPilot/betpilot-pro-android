package com.example.betpilot.models

import androidx.annotation.Keep
import com.example.betpilot.helpers.helpers.traceCatching
import com.example.betpilot.state.PREF_APP_USERNAME
import com.example.betpilot.state.PREF_FANCY_AMOUNT
import com.example.betpilot.state.PREF_MARKET_AMOUNT
import com.example.betpilot.websocket.currentMs
import com.example.pro.khatu.Prefs
import com.example.pro.khatu.models.Fancy
import com.example.pro.khatu.models.PlaceMarketBetPayload
import com.example.pro.khatu.models.RunnerJsonX
import com.example.pro.khatu.value
import com.example.pro.khatu.valueI
import com.google.gson.annotations.SerializedName


data class PlaceFancyBetPayload(

    val fancy_id: String,

    val is_back: String,

    val run: Double,

    val size: Int,

    var stack : Int,
)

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

fun MyAdapterItem.toMarketPlaceBetPayload(isBack: Boolean, forceOdds: Double?) = PlaceMarketBetPayload(
    match_id = Prefs.MATCH_ID.value()!!,
    is_back = if (isBack) "1" else "0",
//                marketName = "Match Odds",
    marketName = this.marketName!!,
    odds = forceOdds ?: (if (isBack) this.back else this.lay)?.toDouble()!!,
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
    val data: Any?,
) : WSPayload(
    action =  "wapis-bhej"
)

@Keep
data class PlaceBetPayload(

    @SerializedName("oddBet")
    val oddBet: PlaceMarketBetPayload? = null,

    @SerializedName("fancyBet")
    val fancyBet: PlaceFancyBetPayload? = null
)

data class SabkoBhejPayload(
    val data: String?
): WSPayload(
    action = "sab-ko-bhej"
)

open class WSPayload(
    val action: String,
    val creationDate: Long = currentMs,
    val creatorId: String = PREF_APP_USERNAME.value()!!,
)