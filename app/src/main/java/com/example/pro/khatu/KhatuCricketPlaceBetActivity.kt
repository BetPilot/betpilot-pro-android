package com.example.pro.khatu

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ballyscorp.onboardingsdk.internal.helpers.ioDispatcher
import com.ballyscorp.onboardingsdk.internal.helpers.log
import com.ballyscorp.onboardingsdk.internal.helpers.mainDispatcher
import com.ballyscorp.onboardingsdk.internal.helpers.traceCatching
import com.ballyscorp.onboardingsdk.internal.helpers.vit
import com.example.betpilot.GET_MARKET_DETAIL_GAP
import com.example.betpilot.R
import com.example.betpilot.helpers.getValueFromPrefs
import com.example.betpilot.helpers.showSToastM
import com.example.pro.khatu.models.GetMatchDetailPayload
import com.example.pro.khatu.models.KhatuCricketGetMatchDetailResponse
import com.example.pro.khatu.models.LayX
import com.example.pro.khatu.models.PlaceMarketBetPayload
import com.example.pro.khatuApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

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

    var fancyTitleList: List<TextView?>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_khatu_cricket_place_bet)

        fancy1Title = findViewById<TextView>(R.id.tv_fancy_1)
        fancy2Title = findViewById<TextView>(R.id.tv_fancy_2)
        fancy3Title = findViewById<TextView>(R.id.tv_fancy_3)
        fancy4Title = findViewById<TextView>(R.id.tv_fancy_4)
        fancy5Title = findViewById<TextView>(R.id.tv_fancy_5)
        fancy6Title = findViewById<TextView>(R.id.tv_fancy_6)
        fancy7Title = findViewById<TextView>(R.id.tv_fancy_7)
        fancy8Title = findViewById<TextView>(R.id.tv_fancy_8)
        fancy9Title = findViewById<TextView>(R.id.tv_fancy_9)
        fancy10Title = findViewById<TextView>(R.id.tv_fancy_10)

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

    }

    override fun onStart() {
        super.onStart()

        vit(R.id.match_id)?.text = Prefs.MATCH_ID.value()
        vit(R.id.match_name)?.text = Prefs.MATCH_NAME.value()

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
                    }

                }
            }
        }
    }

    private suspend fun setupPlaceBetData(res: KhatuCricketGetMatchDetailResponse) {

        refresh?.setTextM(Calendar.getInstance().refreshTime())

        res.data.fancies.forEachIndexed { index, fancy ->
            traceCatching {
                fancyTitleList!!.get(index)!!.setTextM(fancy.name)
            }
        }


        val matchOddsMarket = res.data.markets.first { it.name == "Match Odds" }

        val teamOne = matchOddsMarket.runner_json[0]
        teamOneTitle?.setTextM(teamOne.name)

        teamOneLay?.setTextM(teamOne.lay.firstOrNull()!!.price)
        teamOneLay?.setTag(teamOne.lay.firstOrNull()!!)
        withContext(mainDispatcher) {

            teamOneLay?.setOnClickListener {
                lifecycleScope.launch(ioDispatcher) {
                    traceCatching {
                        val body = PlaceMarketBetPayload(
                            match_id = Prefs.MATCH_ID.value()!!,
                            is_back = "0",
                            marketName = "Match Odds",
                            odds = teamOne.lay.firstOrNull()!!.price?.toDouble()!!,
                            stack = 100,
                            user_id = Prefs.USER_ID.value()?.toInt()!!,
                            market_id = matchOddsMarket.market_id!!,
                            selection_id = teamOne.selection_id
                        )

                        log("Placing Bet: $body")

                        showSToastM("Placing Bet")


                        val res =
                            khatuApi.placeMarketBet(
                                body
                            ).body()!!


                        if(res.status) {
                            showSToastM("Success")
                        }


                    }
                }
            }
        }


        teamOneBack?.setTextM(teamOne.back.firstOrNull()!!.price)
        teamOneBack?.setTag(teamOne.back.firstOrNull()!!)
//        teamOneBack?.setOnClickListener(this@KhatuCricketPlaceBetActivity)

        val teamTwo = matchOddsMarket.runner_json[1]
        teamTwoTitle?.setTextM(teamTwo.name)

        teamTwoLay?.setTextM(teamTwo.lay.firstOrNull()!!.price)
        teamTwoLay?.setTag(teamTwo.lay.firstOrNull()!!)
//        teamTwoLay?.setOnClickListener(this@KhatuCricketPlaceBetActivity)


        teamTwoBack?.setTextM(teamTwo.back.firstOrNull()!!.price)
        teamTwoBack?.setTag(teamTwo.back.firstOrNull()!!)
//        teamTwoBack?.setOnClickListener(this@KhatuCricketPlaceBetActivity)

        val teamThree = matchOddsMarket.runner_json.getOrNull(2)

        teamThree?.let{

            teamThreeTitle?.setTextM(teamThree.name)

            teamThreeLay?.setTextM(teamThree.lay.firstOrNull()!!.price)
            teamThreeLay?.setTag(teamThree.lay.firstOrNull()!!)
//        teamThreeLay?.setOnClickListener(this@KhatuCricketPlaceBetActivity)

            teamThreeBack?.setTextM(teamThree.back.firstOrNull()!!.price)
            teamThreeBack?.setTag(teamThree.back.firstOrNull()!!)
//        teamThreeBack?.setOnClickListener(this@KhatuCricketPlaceBetActivity)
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

fun Calendar.refreshTime(): String {
    return "Last refreshed: ${this.get(Calendar.HOUR_OF_DAY)}:${this.get(Calendar.MINUTE)}:${this.get(Calendar.SECOND)}.${this.get(Calendar.MILLISECOND)}"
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

fun String.value() = getValueFromPrefs(this)

fun String.persist(key: String) = com.example.betpilot.helpers.save(key, this)
fun Int.persist(key: String) = toString().persist(key)

@Deprecated(
    message = "Use persist()",
    ReplaceWith("s.persist(this)")
)
fun String.save(s: String) = com.example.betpilot.helpers.save(this, s)
fun String.save(i: Int) = i.toString().persist(this)
