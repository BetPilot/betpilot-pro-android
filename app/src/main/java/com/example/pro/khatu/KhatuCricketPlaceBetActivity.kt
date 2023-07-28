package com.example.pro.khatu

import android.os.Bundle
import android.view.View
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.LinearLayoutCompat
import androidx.core.view.children
import androidx.lifecycle.lifecycleScope
import com.ballyscorp.onboardingsdk.internal.helpers.gone
import com.ballyscorp.onboardingsdk.internal.helpers.ioDispatcher
import com.ballyscorp.onboardingsdk.internal.helpers.log
import com.ballyscorp.onboardingsdk.internal.helpers.mainDispatcher
import com.ballyscorp.onboardingsdk.internal.helpers.traceCatching
import com.ballyscorp.onboardingsdk.internal.helpers.visible
import com.ballyscorp.onboardingsdk.internal.helpers.vit
import com.example.betpilot.ENABLE_INFINITE_MARKET_DETAIL_LOOP
import com.example.betpilot.GET_MARKET_DETAIL_GAP
import com.example.betpilot.R
import com.example.betpilot.helpers.getValueFromPrefs
import com.example.betpilot.toJson
import com.example.pro.khatu.models.GetMatchDetailPayload
import com.example.pro.khatu.models.KhatuCricketGetMatchDetailResponse
import com.example.pro.khatu.models.LayX
import com.example.pro.khatu.models.PlaceMarketBetPayload
import com.example.pro.khatuApi
import com.example.state.PREF_APP_OUR_PILOT
import com.example.state.PREF_APP_ROLE
import com.example.state.PREF_APP_USERNAME
import com.example.state.PREF_FANCY_AMOUNT
import com.example.state.PREF_MARKET_AMOUNT
import com.example.state.PREF_WEBSITE_USER_NAME
import com.example.websockets.WapisBhejPayload
import com.example.websockets.okHttpClientWS
import com.example.websockets.wsRequest
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.Calendar
import java.util.Date

class KhatuCricketPlaceBetActivity : AppCompatActivity(), View.OnClickListener {

    var fancy1Title: TextView? = null
    var fancy2Title: TextView? = null
    var fancy3Title: TextView? = null
    var fancy4Title: TextView? = null
    var fancy5Title: TextView? = null
    var fancy6Title: TextView? = null
    var fancy7Title: TextView? = null
    var fancy8Title: TextView? = null
    var fancy9Title: TextView? = null
    var fancy10Title: TextView? = null

    var fancy1Layout: LinearLayoutCompat? = null
    var fancy2Layout: LinearLayoutCompat? = null
    var fancy3Layout: LinearLayoutCompat? = null
    var fancy4Layout: LinearLayoutCompat? = null
    var fancy5Layout: LinearLayoutCompat? = null
    var fancy6Layout: LinearLayoutCompat? = null
    var fancy7Layout: LinearLayoutCompat? = null
    var fancy8Layout: LinearLayoutCompat? = null
    var fancy9Layout: LinearLayoutCompat? = null
    var fancy10Layout: LinearLayoutCompat? = null


    var teamOneTitle: TextView? = null
    var teamTwoTitle: TextView? = null
    var teamThreeTitle: TextView? = null

    var teamOneLay: TextView? = null
    var teamTwoLay: TextView? = null
    var teamThreeLay: TextView? = null

    var teamOneBack: TextView? = null
    var teamTwoBack: TextView? = null
    var teamThreeBack: TextView? = null

    var refresh: TextView? = null

    var logcat: LinearLayoutCompat? = null

    var logcatScroller: ScrollView? = null

    var matchOddsMaxText: TextView? = null
    var roleTV: TextView? = null
    var ourPilotTv: TextView? = null

    var fancyTitleList: List<TextView?>? = null
    var fancyLayoutList: List<LinearLayoutCompat?>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_khatu_cricket_place_bet)

        fancy1Title = findViewById(R.id.tv_fancy_1)
        fancy2Title = findViewById(R.id.tv_fancy_2)
        fancy3Title = findViewById(R.id.tv_fancy_3)
        fancy4Title = findViewById(R.id.tv_fancy_4)
        fancy5Title = findViewById(R.id.tv_fancy_5)
        fancy6Title = findViewById(R.id.tv_fancy_6)
        fancy7Title = findViewById(R.id.tv_fancy_7)
        fancy8Title = findViewById(R.id.tv_fancy_8)
        fancy9Title = findViewById(R.id.tv_fancy_9)
        fancy10Title = findViewById(R.id.tv_fancy_10)

        fancy1Layout = findViewById(R.id.ll_fancy_1)
        fancy2Layout = findViewById(R.id.ll_fancy_2)
        fancy3Layout = findViewById(R.id.ll_fancy_3)
        fancy4Layout = findViewById(R.id.ll_fancy_4)
        fancy5Layout = findViewById(R.id.ll_fancy_5)
        fancy6Layout = findViewById(R.id.ll_fancy_6)
        fancy7Layout = findViewById(R.id.ll_fancy_7)
        fancy8Layout = findViewById(R.id.ll_fancy_8)
        fancy9Layout = findViewById(R.id.ll_fancy_9)
        fancy10Layout = findViewById(R.id.ll_fancy_10)



        fancyTitleList = listOf(
            fancy1Title,
            fancy2Title,
            fancy3Title,
            fancy4Title,
            fancy5Title,
            fancy6Title,
            fancy7Title,
            fancy8Title,
            fancy9Title,
            fancy10Title,
        )

        fancyLayoutList = listOf(
            fancy1Layout,
            fancy2Layout,
            fancy3Layout,
            fancy4Layout,
            fancy5Layout,
            fancy6Layout,
            fancy7Layout,
            fancy8Layout,
            fancy9Layout,
            fancy10Layout,
        )


        teamOneTitle = findViewById(R.id.tv_team_one)
        teamTwoTitle = findViewById(R.id.tv_team_two)
        teamThreeTitle = findViewById(R.id.tv_team_three)

        teamOneLay = findViewById(R.id.tv_team_one_lay)
        teamTwoLay = findViewById(R.id.tv_team_two_lay)
        teamThreeLay = findViewById(R.id.tv_team_three_lay)

        teamOneBack = findViewById(R.id.tv_team_one_back)
        teamTwoBack = findViewById(R.id.tv_team_two_back)
        teamThreeBack = findViewById(R.id.tv_team_three_back)


        refresh = findViewById(R.id.refresh)

        logcat = findViewById(R.id.logger)
        logcatScroller = findViewById(R.id.logcat_scroller)

        matchOddsMaxText = findViewById(R.id.match_odds_max)
        roleTV = findViewById(R.id.tv_role)
        ourPilotTv = findViewById(R.id.tv_pilot)

    }

    override fun onStart() {
        super.onStart()


        fancyLayoutList?.forEach {
            it.gone()
        }

    }

    override fun onResume() {
        super.onResume()


        findViewById<TextView>(R.id.tv_username)?.text = PREF_APP_USERNAME.value()
        findViewById<TextView>(R.id.tv_website_username)?.text = PREF_WEBSITE_USER_NAME.value()

        findViewById<TextView>(R.id.et_market_amount)?.text = PREF_MARKET_AMOUNT.value()
        findViewById<TextView>(R.id.et_fancy_amount)?.text = PREF_FANCY_AMOUNT.value()


        vit(R.id.match_id)?.text = Prefs.MATCH_ID.value()
        vit(R.id.match_name)?.text = Prefs.MATCH_NAME.value()

        val role = if (PREF_APP_ROLE.value().equals("pilot", true)) {
            "Pilot"
        } else "Passenger"

        vit(R.id.tv_role)?.text = role

        if (PREF_APP_ROLE.value().equals("Pilot", true)) {
            vit(R.id.tv_pilot)?.text = PREF_APP_OUR_PILOT.value()
        }


        getMarketDetailJob?.cancel()
        getMarketDetailJob = getMarketDetailFromServer()
    }

    var getMarketDetailJob: Job? = null

    private fun getMarketDetailFromServer(): Job {
        getMarketDetailJob?.cancel()

        return lifecycleScope.launch(ioDispatcher) {
            traceCatching {

                while (true) {
                    if (isActive) {
                        log("Getting Market Data : ${System.currentTimeMillis()}")
                        val res =
                            khatuApi.cricketMatchDetail(GetMatchDetailPayload(match_id = Prefs.MATCH_ID.value()!!))
                                .body()!!


                        log("Complete Getting Market Data : ${System.currentTimeMillis()}")

                        setupPlaceBetData(res)

                        log("Complete Setting Market Data : ${System.currentTimeMillis()}")

                        delay(GET_MARKET_DETAIL_GAP)

                        log("Complete Getting and Setting Market Data : ${System.currentTimeMillis()}")

                        if (!ENABLE_INFINITE_MARKET_DETAIL_LOOP) {
                            break;
                        }


                    }

                }
            }
        }
    }

    private suspend fun setupPlaceBetData(res: KhatuCricketGetMatchDetailResponse) {

        refresh?.setTextM(Calendar.getInstance().refreshTime())

        res.data.fancies.forEachIndexed { index, fancy ->
            traceCatching {

                withContext(mainDispatcher){

                    fancyLayoutList!![index]!!.visible()

                    fancyTitleList!![index]!!.setText(fancy.name)
                }
            }
        }


        matchOddsMaxText?.setTextM(res.data.max_stack)

        val matchOddsMarket = res.data.markets.first { it.name == "Match Odds" }


        val teamOne = matchOddsMarket.runner_json[0]
        teamOneTitle?.setTextM(teamOne.name)

        teamOneLay?.setTextM(teamOne.lay.firstOrNull()!!.price)
        teamOneLay?.setTag(teamOne.lay.firstOrNull()!!)
        withContext(mainDispatcher) {

            teamOneLay?.setOnClickListener {
                lifecycleScope.launch(ioDispatcher) {
                    traceCatching {


                        val id = System.currentTimeMillis().toString().drop(5)

                        val amount = PREF_MARKET_AMOUNT.valueI()!!

                        val body = PlaceMarketBetPayload(
                            match_id = Prefs.MATCH_ID.value()!!,
                            is_back = "0",
                            marketName = "Match Odds",
                            odds = teamOne.lay.firstOrNull()!!.price?.toDouble()!!,
                            stack = amount,
                            user_id = Prefs.USER_ID.value()?.toInt()!!,
                            market_id = matchOddsMarket.market_id!!,
                            selection_id = teamOne.selection_id
                        )

                        addToLogs(id, "Bet #$id Processing")


                        val res =
                            khatuApi.placeMarketBet(
                                body
                            ).body()!!


                        if (res.status) {
                            addToLogs(id, "Bet #$id: Success")
                        } else
                            addToLogs(id, "Bet #$id: ${res.message}")


                    }
                }
            }
        }


        teamOneBack?.setTextM(teamOne.back.firstOrNull()!!.price)
        teamOneBack?.setTag(teamOne.back.firstOrNull()!!)
//        teamOneBack?.setOnClickListener(this@KhatuCricketPlaceBetActivity)
        withContext(mainDispatcher) {

            teamOneBack?.setOnClickListener {
                lifecycleScope.launch(ioDispatcher) {
                    traceCatching {


                        val id = System.currentTimeMillis().toString().drop(5)

                        val amount = PREF_MARKET_AMOUNT.valueI()!!

                        val body = PlaceMarketBetPayload(
                            match_id = Prefs.MATCH_ID.value()!!,
                            is_back = "1",
                            marketName = "Match Odds",
                            odds = teamOne.lay.firstOrNull()!!.price?.toDouble()!!,
                            stack = amount,
                            user_id = Prefs.USER_ID.value()?.toInt()!!,
                            market_id = matchOddsMarket.market_id!!,
                            selection_id = teamOne.selection_id
                        )

                        addToLogs(id, "Bet #$id Processing")


                        val res =
                            khatuApi.placeMarketBet(
                                body
                            ).body()!!


                        if (res.status) {
                            addToLogs(id, "Bet #$id: Success")
                        } else
                            addToLogs(id, "Bet #$id: ${res.message}")


                    }
                }
            }
        }


        val teamTwo = matchOddsMarket.runner_json[1]
        teamTwoTitle?.setTextM(teamTwo.name)

        teamTwoLay?.setTextM(teamTwo.lay.firstOrNull()!!.price)
        teamTwoLay?.setTag(teamTwo.lay.firstOrNull()!!)
//        teamTwoLay?.setOnClickListener(this@KhatuCricketPlaceBetActivity)


        withContext(mainDispatcher) {

            teamTwoLay?.setOnClickListener {
                lifecycleScope.launch(ioDispatcher) {
                    traceCatching {


                        val id = System.currentTimeMillis().toString().drop(5)

                        val amount = PREF_MARKET_AMOUNT.valueI()!!

                        val body = PlaceMarketBetPayload(
                            match_id = Prefs.MATCH_ID.value()!!,
                            is_back = "0",
                            marketName = "Match Odds",
                            odds = teamOne.lay.firstOrNull()!!.price?.toDouble()!!,
                            stack = amount,
                            user_id = Prefs.USER_ID.value()?.toInt()!!,
                            market_id = matchOddsMarket.market_id!!,
                            selection_id = teamTwo.selection_id
                        )

                        addToLogs(id, "Bet #$id Processing")


                        val res =
                            khatuApi.placeMarketBet(
                                body
                            ).body()!!


                        if (res.status) {
                            addToLogs(id, "Bet #$id: Success")
                        } else
                            addToLogs(id, "Bet #$id: ${res.message}")


                    }
                }
            }
        }


        teamTwoBack?.setTextM(teamTwo.back.firstOrNull()!!.price)
        teamTwoBack?.setTag(teamTwo.back.firstOrNull()!!)
//        teamTwoBack?.setOnClickListener(this@KhatuCricketPlaceBetActivity)

        withContext(mainDispatcher) {

            teamTwoBack?.setOnClickListener {
                lifecycleScope.launch(ioDispatcher) {
                    traceCatching {


                        val id = System.currentTimeMillis().toString().drop(5)

                        val amount = PREF_MARKET_AMOUNT.valueI()!!

                        val body = PlaceMarketBetPayload(
                            match_id = Prefs.MATCH_ID.value()!!,
                            is_back = "1",
                            marketName = "Match Odds",
                            odds = teamOne.lay.firstOrNull()!!.price?.toDouble()!!,
                            stack = amount,
                            user_id = Prefs.USER_ID.value()?.toInt()!!,
                            market_id = matchOddsMarket.market_id!!,
                            selection_id = teamTwo.selection_id
                        )

                        addToLogs(id, "Bet #$id Processing")


                        val res =
                            khatuApi.placeMarketBet(
                                body
                            ).body()!!


                        if (res.status) {
                            addToLogs(id, "Bet #$id: Success")
                        } else
                            addToLogs(id, "Bet #$id: ${res.message}")


                    }
                }
            }
        }

        val teamThree = matchOddsMarket.runner_json.getOrNull(2)

        teamThree?.let {

            teamThreeTitle?.setTextM(teamThree.name)

            teamThreeLay?.setTextM(teamThree.lay.firstOrNull()!!.price)
            teamThreeLay?.setTag(teamThree.lay.firstOrNull()!!)
//        teamThreeLay?.setOnClickListener(this@KhatuCricketPlaceBetActivity)


            withContext(mainDispatcher) {

                teamThreeLay?.setOnClickListener {
                    lifecycleScope.launch(ioDispatcher) {
                        traceCatching {


                            val id = System.currentTimeMillis().toString().drop(5)

                            val amount = PREF_MARKET_AMOUNT.valueI()!!

                            val body = PlaceMarketBetPayload(
                                match_id = Prefs.MATCH_ID.value()!!,
                                is_back = "0",
                                marketName = "Match Odds",
                                odds = teamOne.lay.firstOrNull()!!.price?.toDouble()!!,
                                stack = amount,
                                user_id = Prefs.USER_ID.value()?.toInt()!!,
                                market_id = matchOddsMarket.market_id!!,
                                selection_id = teamThree.selection_id
                            )

                            addToLogs(id, "Bet #$id Processing")


                            val res =
                                khatuApi.placeMarketBet(
                                    body
                                ).body()!!


                            if (res.status) {
                                addToLogs(id, "Bet #$id: Success")
                            } else
                                addToLogs(id, "Bet #$id: ${res.message}")


                        }
                    }
                }
            }

            teamThreeBack?.setTextM(teamThree.back.firstOrNull()!!.price)
            teamThreeBack?.setTag(teamThree.back.firstOrNull()!!)
//        teamThreeBack?.setOnClickListener(this@KhatuCricketPlaceBetActivity)


            withContext(mainDispatcher) {

                teamThreeBack?.setOnClickListener {
                    lifecycleScope.launch(ioDispatcher) {
                        traceCatching {


                            val id = System.currentTimeMillis().toString().drop(5)

                            val amount = PREF_MARKET_AMOUNT.valueI()!!

                            val body = PlaceMarketBetPayload(
                                match_id = Prefs.MATCH_ID.value()!!,
                                is_back = "1",
                                marketName = "Match Odds",
                                odds = teamOne.lay.firstOrNull()!!.price?.toDouble()!!,
                                stack = amount,
                                user_id = Prefs.USER_ID.value()?.toInt()!!,
                                market_id = matchOddsMarket.market_id!!,
                                selection_id = teamThree.selection_id
                            )

                            addToLogs(id, "Bet #$id Processing")


                            val res =
                                khatuApi.placeMarketBet(
                                    body
                                ).body()!!


                            if (res.status) {
                                addToLogs(id, "Bet #$id: Success")
                            } else
                                addToLogs(id, "Bet #$id: ${res.message}")


                        }
                    }
                }
            }
        }


    }

    private fun addToLogs(id: String, s: String) {
        log("addToLogs() called with: id = $id, s = $s")
        lifecycleScope.launch(
            ioDispatcher
        ) {
            withContext(mainDispatcher) {
                traceCatching {

//                    logcatScroller?.scrollToBottom()

                    val textView = TextView(this@KhatuCricketPlaceBetActivity).apply {
                        setId(id.toInt())
                        setText(s)
                    }

//                    logcat!!.addView(textView)

                    logcat!!.addView(textView , 0)

//                    logcatScroller?.scrollToBottom()
                }
            }
        }
    }

    override fun onClick(v: View?) {
        val tag = v?.tag
        println(tag)


        val layX = tag as? LayX
        val price = layX?.price
        val size = layX?.size
        val status = layX?.status


        val isBack = "1"


//        lifecycleScope.launch(ioDispatcher) {
//            traceCatching {
//
//                val res =
//                    khatuApi.placeMarketBet(
//                        PlaceMarketBetPayload(
//                            match_id = Prefs.MATCH_ID.prefs()!!,
//                            is_back = isBack,
//                            marketName = "Match Odds",
//                            odds = price?.toDouble()!!,
//                            stack = 100,
//                            user_id = Prefs.USER_ID.prefs()!!,
//                            market_id =
//                        )
//                    )
//                        .body()!!
//
//
//            }
//        }
    }



    var webSocket: WebSocket? = null

    fun initiateWS() {
        webSocket?.cancel()


        webSocket =
            okHttpClientWS.newWebSocket(wsRequest(), myWebSocketListener)
    }


    object myWebSocketListener : WebSocketListener() {

        override fun onOpen(webSocket: WebSocket, response: Response) {
            log("onOpen() called with: webSocket = $webSocket, response = $response")
            log("onOpen:")
            webSocket.send("Android Device Connected")

            webSocket.send(WapisBhejPayload(joBhejnaHai = Date().time).toJson())
        }

        override fun onMessage(webSocket: WebSocket, text: String) {
            log("onMessage() called with: webSocket = $webSocket, text = $text")
            super.onMessage(webSocket, text)
            log("onMessage: $text")
        }

        override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
            log(
                "onClosing() called with: webSocket = $webSocket, code = $code, reason = $reason"
            )
            super.onClosing(webSocket, code, reason)
            log("onClosing: $code $reason")
        }

        override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
            log("onClosed() called with: webSocket = $webSocket, code = $code, reason = $reason")
            super.onClosed(webSocket, code, reason)
            log("onClosed: $code $reason")
        }

        override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
            log("onFailure() called with: webSocket = $webSocket, t = $t, response = $response")
            log("onFailure: ${t.message} $response")
            super.onFailure(webSocket, t, response)
        }
    }
}

fun Calendar.refreshTime(): String {
    return "${this.get(Calendar.HOUR_OF_DAY)}:${this.get(Calendar.MINUTE)}:${
        this.get(
            Calendar.SECOND
        )
    }.${this.get(Calendar.MILLISECOND)}"
}

//private fun Instant.refreshTime(): String {
//    return
//}

//private fun Date.refreshTime(): String {
//    this.seconds
//}

suspend fun TextView.setTextM(name: String) = withContext(mainDispatcher) {
    setText(name)
}

suspend fun TextView.setTextM(name: Int) = setTextM(name.toString())

fun String.value() = getValueFromPrefs(this)
fun String.valueI() = getValueFromPrefs(this)?.toInt()

fun String.persist(key: String) = com.example.betpilot.helpers.save(key, this)
fun Int.persist(key: String) = toString().persist(key)

@Deprecated(
    message = "Use persist()",
    ReplaceWith("s.persist(this)")
)
fun String.save(s: String) = com.example.betpilot.helpers.save(this, s)
fun String.save(i: Int) = i.toString().persist(this)

fun ScrollView.scrollToBottom() {
    val lastChild = children.lastOrNull() ?: return
    val bottom = lastChild.bottom + paddingBottom
    val currentY = height + scrollY
    val alreadyAtBottom = bottom <= currentY
    if (!alreadyAtBottom) {
        val delta = bottom - currentY
        smoothScrollBy(0, delta)
    } else {
        // already at bottom, do nothing
    }
}
