package com.example.pro.khatu

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.widget.LinearLayoutCompat
import androidx.core.view.children
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.example.betpilot.ENABLE_INFINITE_MARKET_DETAIL_LOOP
import com.example.betpilot.GET_MARKET_DETAIL_GAP
import com.example.betpilot.R
import com.example.betpilot.RECEIVE_BETS_FROM_OUR_PILOT_ONLY
import com.example.betpilot.RECEIVE_WS_BETS_FOR_PASSENGERS_ONLY
import com.example.betpilot.helpers.getValueFromPrefs
import com.example.betpilot.helpers.helpers.MyAppException
import com.example.betpilot.helpers.helpers.WebsiteLoggedInActivity
import com.example.betpilot.helpers.helpers.gone
import com.example.betpilot.helpers.helpers.ioDispatcher
import com.example.betpilot.helpers.helpers.log
import com.example.betpilot.helpers.helpers.mainDispatcher
import com.example.betpilot.helpers.helpers.onIO
import com.example.betpilot.helpers.helpers.traceCatching
import com.example.betpilot.helpers.helpers.vib
import com.example.betpilot.helpers.helpers.vir
import com.example.betpilot.helpers.helpers.visible
import com.example.betpilot.helpers.helpers.vit
import com.example.betpilot.helpers.helpers.viv
import com.example.betpilot.helpers.helpers.withMain
import com.example.betpilot.helpers.openScreen
import com.example.betpilot.helpers.prefsManager
import com.example.betpilot.models.PlaceFancyBetPayload
import com.example.betpilot.toJson
import com.example.betpilot.toPlaceBetWSPayload
import com.example.betpilot.websocket.incomingChannel
import com.example.betpilot.websocket.sendOnWs
import com.example.betpilot.models.MyAdapterItem
import com.example.betpilot.models.PlaceBetPayload
import com.example.betpilot.models.PlaceBetWSPayload
import com.example.betpilot.models.SabkoBhejPayload
import com.example.betpilot.models.getOddsAdapterItemList
import com.example.betpilot.models.toFancyBetPayload
import com.example.betpilot.models.toMarketPlaceBetPayload
import com.example.betpilot.pro.khatu.KhatuSuccessfulBetsActivity
import com.example.pro.FANCY_BET_ENDPOINT
import com.example.pro.MARKET_BET_ENDPOINT
import com.example.pro.khatu.models.Fancy
import com.example.pro.khatu.models.GetMatchDetailPayload
import com.example.pro.khatu.models.KhatuCricketGetMatchDetailResponse
import com.example.pro.khatu.models.LayX
import com.example.pro.khatu.models.Market
import com.example.pro.khatu.models.PlaceMarketBetPayload
import com.example.pro.khatuApi
import com.example.pro.khatuBalance
import com.example.betpilot.state.PREF_APP_OUR_PILOT
import com.example.betpilot.state.PREF_APP_ROLE
import com.example.betpilot.state.PREF_APP_USERNAME
import com.example.betpilot.state.PREF_FANCY_AMOUNT
import com.example.betpilot.state.PREF_MARKET_AMOUNT
import com.example.betpilot.state.PREF_WEBSITE_USER_ID
import com.example.betpilot.state.PREF_WEBSITE_USER_NAME
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

class KhatuCricketPlaceBetActivity : WebsiteLoggedInActivity(), View.OnClickListener {

    val marketOddsAdapter = MarketOddsAdapter()

    val fancyAdapter = MarketOddsAdapter()

    var refresh: TextView? = null

    var logcat: LinearLayoutCompat? = null

    var logcatScroller: ScrollView? = null

    var matchOddsMaxText: TextView? = null

    lateinit var balance: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_khatu_cricket_place_bet)

        initUI()

        setupUI()
    }

    private fun setupUI() {
        listOf(
            bookmakerHeader,
            fancyHeader,
            oddsHeader
        ).forEach { it.gone() }


        vib(R.id.placed_bets)?.setOnClickListener { openScreen(KhatuSuccessfulBetsActivity::class.java) }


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

        rvMarketOdds.adapter = marketOddsAdapter
        marketOddsAdapter.setItemClickListener { item, isBack ->
            placeOddsBet(item, isBack)
        }

        rvFancy.adapter = fancyAdapter
        fancyAdapter.setItemClickListener { item, isFirstOptionClicked ->
            placeFancyBet(item, isFirstOptionClicked)
        }
    }

    private fun initUI() {
        refresh = findViewById(R.id.refresh)
        logcat = findViewById(R.id.logger)
        logcatScroller = findViewById(R.id.logcat_scroller)
        matchOddsMaxText = findViewById(R.id.match_odds_max)
        rvMarketOdds = vir(R.id.rv_market_odds)!!
        rvFancy = vir(R.id.rv_fancy)!!
        oddsHeader = viv(R.id.match_odds_header)!!
        fancyHeader = viv(R.id.fancy_header)!!
        bookmakerHeader = viv(R.id.bookmaker_header)!!

        balance = vit(R.id.balance)!!

    }

    lateinit var rvMarketOdds: RecyclerView
    lateinit var rvFancy: RecyclerView
    lateinit var oddsHeader: View
    lateinit var fancyHeader: View
    lateinit var bookmakerHeader: View

    private fun placeOddsBet(item: MyAdapterItem, isBack: Boolean) {
        onIO {

//            val amount = PREF_MARKET_AMOUNT.valueI()!!

//            val body = PlaceMarketBetPayload(
//                match_id = Prefs.MATCH_ID.value()!!,
//                is_back = if (isBack) "1" else "0",
////                marketName = "Match Odds",
//                marketName = item.marketName,
//                odds = if(isBack) item.back else item.lay,
//                stack = amount,
//                user_id = Prefs.USER_ID.value()?.toInt()!!,
//                market_id = item.marketId,
//                selection_id = item.selectionId
//            )


            val body = item.toMarketPlaceBetPayload(isBack)

            val id = System.currentTimeMillis().toString().drop(5)


            emitOddBetOnSocket(id, body)

            placeMarketBetToServer(id = id, payload = body)


        }
    }

    private fun placeFancyBet(item: MyAdapterItem, isFirstOptionClicked: Boolean) {
        onIO {

            val body = item.toFancyBetPayload(isFirstOptionClicked)

            val id = System.currentTimeMillis().toString().drop(5)

            placeFancyBetToServer(payload = body, id = id)

        }
    }

    private suspend fun placeFancyBetToServer(payload: PlaceFancyBetPayload, id: String) {

        addToLogs(id, "Bet Processing - Amount : ${payload.stack}")

        val res = khatuApi.placeFancyBet(payload).body()!!

        if (res.status) {
            addToLogs(id, "Bet Success")
        } else
            addToLogs(id, res.message)
    }

    private suspend fun placeMarketBetToServer(payload: PlaceMarketBetPayload, id: String) {

        addToLogs(id, "Bet Processing - Amount : ${payload.stack}")

        val res = khatuApi.placeMarketBet(payload).body()!!

        if (res.status) {
            addToLogs(id, "Bet Success")
        } else
            addToLogs(id, res.message)
    }

    private fun emitOddBetOnSocket(id: String, payload: PlaceMarketBetPayload) {
        log("emitOddBetOnSocket() called with: id = $id, payload = $payload")

        if (!PREF_APP_ROLE.value().equals("pilot", true)) {
            log("ABORT! Not a Pilot")
            return
        }
        addToLogs(id, "Bet Take Off")

        sendOnWs(
            SabkoBhejPayload(
                data = PlaceBetWSPayload(
                    url = MARKET_BET_ENDPOINT,
                    betPlaceData = PlaceBetPayload(
                        oddBet = payload
                    )

                ).toJson()
            ).toJson()
        )

    }

    override fun onResume() {
        super.onResume()

        ensureWebsiteToken()


        setupSocketListener()

        startListeningBalance()


        getMarketDetailJob?.cancel()
        getMarketDetailJob = getMarketDetailFromServer()
    }

    private fun startListeningBalance() {
        onIO {
            khatuBalance.collect {
                traceCatching {
                    withMain {
                        balance.setText(it.toString())
                    }
                }
            }
        }

    }

    private fun setupSocketListener() {
        socketMessagesJob?.cancel()
//        socketMessagesJob = onIO {
//            incomingWsMessages.collect {
//                processWSMessages(it)
//            }
//        }

        socketMessagesJob = onIO {
            while (true) {
                traceCatching {

                    val wsMessage = incomingChannel.receive()

                    processWSMessages(wsMessage)
                }
            }
        }
    }

    private suspend fun processWSMessages(s: String) {
        log("processWSMessages() called with: s = $s")
        traceCatching {

            if (!PREF_APP_ROLE.value().equals("passenger", true)
                && RECEIVE_WS_BETS_FOR_PASSENGERS_ONLY
            ) {
                log("ABORT! Not a passenger")
                return@traceCatching
            }

            val placeBetWSPayload = s.toPlaceBetWSPayload()


            val ourPilot = PREF_APP_OUR_PILOT.value()
            if (!ourPilot.equals(placeBetWSPayload.creatorId, true)
                && RECEIVE_BETS_FROM_OUR_PILOT_ONLY
            ) {
                log("ABORT! Not our pilot - ${placeBetWSPayload.creatorId}, our pilot: $ourPilot")
                return@traceCatching

            }

            when (placeBetWSPayload.url) {
                MARKET_BET_ENDPOINT -> {
                    placeOddsBetWS(placeBetWSPayload)
                }

                FANCY_BET_ENDPOINT -> {
                    placeFancyBetWS(placeBetWSPayload)
                }

                else -> {
                    log("Unhandled Case: ${placeBetWSPayload.url}")
                }
            }
        }
    }

    private suspend fun placeOddsBetWS(placeBetWSPayload: PlaceBetWSPayload) {
        val id = System.currentTimeMillis().toString().drop(5)

        addToLogs(id, "Bet Landing")

        placeMarketBetToServerWS(placeBetWSPayload.betPlaceData.oddBet!!, id)
    }

    private suspend fun placeFancyBetWS(placeBetWSPayload: PlaceBetWSPayload) {
        val id = System.currentTimeMillis().toString().drop(5)

        addToLogs(id, "Bet Landing")

        placeFancyBetToServerWS(placeBetWSPayload.betPlaceData.fancyBet!!, id)
    }

    private suspend fun placeMarketBetToServerWS(oddBet: PlaceMarketBetPayload, id: String) {

        oddBet.stack = PREF_MARKET_AMOUNT.valueI()!!
        oddBet.user_id = PREF_WEBSITE_USER_ID.valueI()!!

        placeMarketBetToServer(payload = oddBet, id = id)
    }

    private suspend fun placeFancyBetToServerWS(fancyBetPayload: PlaceFancyBetPayload, id: String) {

        fancyBetPayload.stack = PREF_MARKET_AMOUNT.valueI()!!

        placeFancyBetToServer(payload = fancyBetPayload, id = id)
    }

    var getMarketDetailJob: Job? = null
    var socketMessagesJob: Job? = null

    private fun getMarketDetailFromServer(): Job {
        getMarketDetailJob?.cancel()

        return lifecycleScope.launch(ioDispatcher) {
            traceCatching {

                while (true) {
                    if (isActive) {

                        ensureWebsiteTokenWhenBg()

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
                            break
                        }


                    }

                }
            }
        }
    }

    private suspend fun setupPlaceBetData(res: KhatuCricketGetMatchDetailResponse) {

        refresh?.setTextM(Calendar.getInstance().refreshTime())


        matchOddsMaxText?.setTextM(res.data.max_stack)


        val matchOddsMarket = res.data.markets.first { it.name == "Match Odds" }

        setupMarketOdds(matchOddsMarket)


        val fancyMarket = res.data.fancies

        setupFancy(fancyMarket)


//        res.data.fancies.forEachIndexed { index, fancy ->
//            traceCatching {
//
//                withContext(mainDispatcher) {
//
//                    fancyLayoutList!![index]!!.visible()
//
//                    fancyTitleList!![index]!!.setText(fancy.name)
//                }
//            }
//        }


//        val teamOne = matchOddsMarket.runner_json[0]
//        teamOneTitle?.setTextM(teamOne.name)
//
//        teamOneLay?.setTextM(teamOne.lay.firstOrNull()!!.price)
//        teamOneLay?.setTag(teamOne.lay.firstOrNull()!!)
//        withContext(mainDispatcher) {
//
//            teamOneLay?.setOnClickListener {
//                lifecycleScope.launch(ioDispatcher) {
//                    traceCatching {
//
//
//                        val id = System.currentTimeMillis().toString().drop(5)
//
//                        val amount = PREF_MARKET_AMOUNT.valueI()!!
//
//                        val body = PlaceMarketBetPayload(
//                            match_id = Prefs.MATCH_ID.value()!!,
//                            is_back = "0",
//                            marketName = "Match Odds",
//                            odds = teamOne.lay.firstOrNull()!!.price?.toDouble()!!,
//                            stack = amount,
//                            user_id = Prefs.USER_ID.value()?.toInt()!!,
//                            market_id = matchOddsMarket.market_id!!,
//                            selection_id = teamOne.selection_id
//                        )
//
//                        addToLogs(id, "Bet #$id Processing")
//
//
//                        val res =
//                            khatuApi.placeMarketBet(
//                                body
//                            ).body()!!
//
//
//                        if (res.status) {
//                            addToLogs(id, "Bet #$id: Success")
//                        } else
//                            addToLogs(id, "Bet #$id: ${res.message}")
//
//
//                    }
//                }
//            }
//        }
//
//
//        teamOneBack?.setTextM(teamOne.back.firstOrNull()!!.price)
//        teamOneBack?.setTag(teamOne.back.firstOrNull()!!)
////        teamOneBack?.setOnClickListener(this@KhatuCricketPlaceBetActivity)
//        withContext(mainDispatcher) {
//
//            teamOneBack?.setOnClickListener {
//                lifecycleScope.launch(ioDispatcher) {
//                    traceCatching {
//
//
//                        val id = System.currentTimeMillis().toString().drop(5)
//
//                        val amount = PREF_MARKET_AMOUNT.valueI()!!
//
//                        val body = PlaceMarketBetPayload(
//                            match_id = Prefs.MATCH_ID.value()!!,
//                            is_back = "1",
//                            marketName = "Match Odds",
//                            odds = teamOne.lay.firstOrNull()!!.price?.toDouble()!!,
//                            stack = amount,
//                            user_id = Prefs.USER_ID.value()?.toInt()!!,
//                            market_id = matchOddsMarket.market_id!!,
//                            selection_id = teamOne.selection_id
//                        )
//
//                        addToLogs(id, "Bet #$id Processing")
//
//
//                        val res =
//                            khatuApi.placeMarketBet(
//                                body
//                            ).body()!!
//
//
//                        if (res.status) {
//                            addToLogs(id, "Bet #$id: Success")
//                        } else
//                            addToLogs(id, "Bet #$id: ${res.message}")
//
//
//                    }
//                }
//            }
//        }
//
//
//        val teamTwo = matchOddsMarket.runner_json[1]
//        teamTwoTitle?.setTextM(teamTwo.name)
//
//        teamTwoLay?.setTextM(teamTwo.lay.firstOrNull()!!.price)
//        teamTwoLay?.setTag(teamTwo.lay.firstOrNull()!!)
////        teamTwoLay?.setOnClickListener(this@KhatuCricketPlaceBetActivity)
//
//
//        withContext(mainDispatcher) {
//
//            teamTwoLay?.setOnClickListener {
//                lifecycleScope.launch(ioDispatcher) {
//                    traceCatching {
//
//
//                        val id = System.currentTimeMillis().toString().drop(5)
//
//                        val amount = PREF_MARKET_AMOUNT.valueI()!!
//
//                        val body = PlaceMarketBetPayload(
//                            match_id = Prefs.MATCH_ID.value()!!,
//                            is_back = "0",
//                            marketName = "Match Odds",
//                            odds = teamOne.lay.firstOrNull()!!.price?.toDouble()!!,
//                            stack = amount,
//                            user_id = Prefs.USER_ID.value()?.toInt()!!,
//                            market_id = matchOddsMarket.market_id!!,
//                            selection_id = teamTwo.selection_id
//                        )
//
//                        addToLogs(id, "Bet #$id Processing")
//
//
//                        val res =
//                            khatuApi.placeMarketBet(
//                                body
//                            ).body()!!
//
//
//                        if (res.status) {
//                            addToLogs(id, "Bet #$id: Success")
//                        } else
//                            addToLogs(id, "Bet #$id: ${res.message}")
//
//
//                    }
//                }
//            }
//        }
//
//
//        teamTwoBack?.setTextM(teamTwo.back.firstOrNull()!!.price)
//        teamTwoBack?.setTag(teamTwo.back.firstOrNull()!!)
//        teamTwoBack?.setOnClickListener(this@KhatuCricketPlaceBetActivity)

//        withContext(mainDispatcher) {
//
//            teamTwoBack?.setOnClickListener {
//                lifecycleScope.launch(ioDispatcher) {
//                    traceCatching {
//
//
//                        val id = System.currentTimeMillis().toString().drop(5)
//
//                        val amount = PREF_MARKET_AMOUNT.valueI()!!
//
//                        val body = PlaceMarketBetPayload(
//                            match_id = Prefs.MATCH_ID.value()!!,
//                            is_back = "1",
//                            marketName = "Match Odds",
//                            odds = teamOne.lay.firstOrNull()!!.price?.toDouble()!!,
//                            stack = amount,
//                            user_id = Prefs.USER_ID.value()?.toInt()!!,
//                            market_id = matchOddsMarket.market_id!!,
//                            selection_id = teamTwo.selection_id
//                        )
//
//                        addToLogs(id, "Bet #$id Processing")
//
//
//                        val res =
//                            khatuApi.placeMarketBet(
//                                body
//                            ).body()!!
//
//
//                        if (res.status) {
//                            addToLogs(id, "Bet #$id: Success")
//                        } else
//                            addToLogs(id, "Bet #$id: ${res.message}")
//
//
//                    }
//                }
//            }
//        }

//        val teamThree = matchOddsMarket.runner_json.getOrNull(2)

//        teamThree?.let {
//
//            teamThreeTitle?.setTextM(teamThree.name)
//
//            teamThreeLay?.setTextM(teamThree.lay.firstOrNull()!!.price)
//            teamThreeLay?.setTag(teamThree.lay.firstOrNull()!!)
////        teamThreeLay?.setOnClickListener(this@KhatuCricketPlaceBetActivity)
//
//
//            withContext(mainDispatcher) {
//
//                teamThreeLay?.setOnClickListener {
//                    lifecycleScope.launch(ioDispatcher) {
//                        traceCatching {
//
//
//                            val id = System.currentTimeMillis().toString().drop(5)
//
//                            val amount = PREF_MARKET_AMOUNT.valueI()!!
//
//                            val body = PlaceMarketBetPayload(
//                                match_id = Prefs.MATCH_ID.value()!!,
//                                is_back = "0",
//                                marketName = "Match Odds",
//                                odds = teamOne.lay.firstOrNull()!!.price?.toDouble()!!,
//                                stack = amount,
//                                user_id = Prefs.USER_ID.value()?.toInt()!!,
//                                market_id = matchOddsMarket.market_id!!,
//                                selection_id = teamThree.selection_id
//                            )
//
//                            addToLogs(id, "Bet #$id Processing")
//
//
//                            val res =
//                                khatuApi.placeMarketBet(
//                                    body
//                                ).body()!!
//
//
//                            if (res.status) {
//                                addToLogs(id, "Bet #$id: Success")
//                            } else
//                                addToLogs(id, "Bet #$id: ${res.message}")
//
//
//                        }
//                    }
//                }
//            }
//
//            teamThreeBack?.setTextM(teamThree.back.firstOrNull()!!.price)
//            teamThreeBack?.setTag(teamThree.back.firstOrNull()!!)
////        teamThreeBack?.setOnClickListener(this@KhatuCricketPlaceBetActivity)
//
//
//            withContext(mainDispatcher) {
//
//                teamThreeBack?.setOnClickListener {
//                    lifecycleScope.launch(ioDispatcher) {
//                        traceCatching {
//
//
//                            val id = System.currentTimeMillis().toString().drop(5)
//
//                            val amount = PREF_MARKET_AMOUNT.valueI()!!
//
//                            val body = PlaceMarketBetPayload(
//                                match_id = Prefs.MATCH_ID.value()!!,
//                                is_back = "1",
//                                marketName = "Match Odds",
//                                odds = teamOne.lay.firstOrNull()!!.price?.toDouble()!!,
//                                stack = amount,
//                                user_id = Prefs.USER_ID.value()?.toInt()!!,
//                                market_id = matchOddsMarket.market_id!!,
//                                selection_id = teamThree.selection_id
//                            )
//
//                            addToLogs(id, "Bet #$id Processing")
//
//
//                            val res =
//                                khatuApi.placeMarketBet(
//                                    body
//                                ).body()!!
//
//
//                            if (res.status) {
//                                addToLogs(id, "Bet #$id: Success")
//                            } else
//                                addToLogs(id, "Bet #$id: ${res.message}")
//
//
//                        }
//                    }
//                }
//            }
//        }


    }

    private suspend fun setupFancy(fancyMarket: List<Fancy>) {
        traceCatching {

            val rvData = fancyMarket.getFancyAdapterItemList()


            withMain {

                fancyAdapter.setRVData(rvData)
                fancyHeader.visible()
            }
        }

    }

    private suspend fun setupMarketOdds(matchOddsMarket: Market) {
        val rvMarketOddsData =
            matchOddsMarket.runner_json.getOddsAdapterItemList(
                marketId = matchOddsMarket.market_id,
                marketName = matchOddsMarket.name
            )

        withMain {
            marketOddsAdapter.setRVData(rvMarketOddsData)
            oddsHeader.visible()
        }
    }

    private fun addToLogs(id: String, msg: String) {
        log("addToLogs() called with: id = $id, s = $msg")
        lifecycleScope.launch(
            ioDispatcher
        ) {
            withContext(mainDispatcher) {
                traceCatching {

//                    logcatScroller?.scrollToBottom()

                    val textView = TextView(this@KhatuCricketPlaceBetActivity).apply {
                        setId(id.toInt())
                        setText("#$id: $msg")
                    }

//                    logcat!!.addView(textView)

                    logcat!!.addView(textView, 0)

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

}

private fun List<Fancy>.getFancyAdapterItemList(): List<MyAdapterItem> {
    return mapNotNull {
        traceCatching {
//            it.name!!
//            it.fancy_id!!
            MyAdapterItem(fancy = it)
        }.getOrNull()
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

fun String.clearPref() = prefsManager.clear(this)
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


fun TextView.setText(lay: Float) = setText(lay.toString())
fun TextView.setText(lay: Double) = setText(lay.toString())


class MarketOddsAdapter : RecyclerView.Adapter<MarketOddsAdapter.ViewHolder>() {

    var data = listOf<MyAdapterItem>()

    var onItemClickListener: MarketOddsAdapterItemClickListener? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // inflates the card_view_design view
        // that is used to hold list item
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_market_odds, parent, false)

        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return data.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = data[position]


        holder.apply {

            positiveButton.setOnClickListener { onItemClickListener?.invoke(item, true) }
            negativeButton.setOnClickListener { onItemClickListener?.invoke(item, false) }



            name.setText(item.name)

            negativeButton.apply {
                item.lay?.let { setText(it) }
            }


            positiveButton.apply {
                item.back?.let { setText(it) }
            }

            //FOR FANCY
            item.fancy?.let { fancy ->
                name.setText(fancy.name)

                positiveButton.setText(fancy.session_value_yes.toString())

                negativeButton.setText(fancy.session_value_no.toString())
            }


        }
    }

    fun setItemClickListener(block: MarketOddsAdapterItemClickListener) {
        onItemClickListener = block
    }


    @SuppressLint("NotifyDataSetChanged")
    fun setRVData(list: List<MyAdapterItem>) {
        data = list
        notifyDataSetChanged()
    }


    // Holds the views for adding it to image and text
    class ViewHolder(ItemView: View) : RecyclerView.ViewHolder(ItemView) {
        val root: View = itemView.findViewById(R.id.root)
        val name: TextView = itemView.vit(R.id.tv_team_name)!!
        val positiveButton: TextView = itemView.vit(R.id.tv_team_back)!!
        val negativeButton: TextView = itemView.vit(R.id.tv_team_lay)!!
    }
}

typealias MarketOddsAdapterItemClickListener = (MyAdapterItem, Boolean) -> Unit


