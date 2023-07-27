package com.example.pro.khatu

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ballyscorp.onboardingsdk.internal.helpers.ioDispatcher
import com.ballyscorp.onboardingsdk.internal.helpers.traceCatching
import com.ballyscorp.onboardingsdk.internal.helpers.vit
import com.example.betpilot.R
import com.example.betpilot.helpers.pString
import com.example.pro.khatu.models.GetMatchDetailPayload
import com.example.pro.khatu.models.KhatuCricketGetMatchDetailResponse
import com.example.pro.khatuApi
import kotlinx.coroutines.launch

class KhatuCricketPlaceBetActivity : AppCompatActivity() {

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

    }

    override fun onStart() {
        super.onStart()

        vit(R.id.match_id)?.text = Prefs.MATCH_ID.prefs()
        vit(R.id.match_name)?.text = Prefs.MATCH_NAME.prefs()

        lifecycleScope.launch(ioDispatcher) {
            traceCatching {

                val res =
                    khatuApi.cricketMatchDetail(GetMatchDetailPayload(match_id = Prefs.MATCH_ID.prefs()!!))
                        .body()!!

                setupPlaceBetData(res)
            }


        }
    }

    private fun setupPlaceBetData(res: KhatuCricketGetMatchDetailResponse) {
        res.data.fancies.forEachIndexed { index, fancy ->
            traceCatching {
                fancyTitleList!!.get(index)!!.setText(fancy.name)
            }
        }


        val matchOddsMarket = res.data.markets.first { it.name == "Match Odds" }

        val teamOne = matchOddsMarket.runner_json[0]
        teamOneTitle?.setText(teamOne.name)
        teamOneLay?.setText(teamOne.lay.firstOrNull()!!.price)
        teamOneBack?.setText(teamOne.back.firstOrNull()!!.price)

        val teamTwo = matchOddsMarket.runner_json[1]
        teamTwoTitle?.setText(teamTwo.name)
        teamTwoLay?.setText(teamTwo.lay.firstOrNull()!!.price)
        teamTwoBack?.setText(teamTwo.back.firstOrNull()!!.price)

        val teamThree = matchOddsMarket.runner_json[2]
        teamThreeTitle?.setText(teamThree.name)
        teamThreeLay?.setText(teamThree.lay.firstOrNull()!!.price)
        teamThreeBack?.setText(teamThree.back.firstOrNull()!!.price)








    }
}

fun String.prefs() = pString(this)

fun String.save(s: String) = com.example.betpilot.helpers.save(this, s)
fun String.save(i: Int) = save(i.toString())
