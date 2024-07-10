package com.example.pro.button

import android.os.Bundle
import android.view.KeyEvent
import android.widget.EditText
import androidx.lifecycle.lifecycleScope
import com.example.betpilot.BETFAIR_APPKEY
import com.example.betpilot.R
import com.example.betpilot.helpers.helpers.WebsiteLoggedInActivity
import com.example.betpilot.helpers.helpers.ioDispatcher
import com.example.betpilot.helpers.helpers.log
import com.example.betpilot.helpers.helpers.showSToast
import com.example.betpilot.helpers.helpers.traceCatching
import com.example.betpilot.helpers.helpers.vid
import com.example.betpilot.helpers.helpers.viv
import com.example.betpilot.helpers.helpers.withMain
import com.example.betpilot.state.PREF_APP_OUR_PILOTS
import com.example.betpilot.state.PREF_BUTTON_VOLUME_DOWN_PAYLOAD
import com.example.betpilot.state.PREF_BUTTON_VOLUME_UP_PAYLOAD
import com.example.betpilot.state.PREF_WEBSITE_SAVE_DATA
import com.example.betpilot.state.PREF_WEBSITE_TOKEN
import com.example.pro.khatu.persist
import com.example.pro.khatu.value
import com.google.android.material.button.MaterialButton
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.piesocket.channels.PieSocket
import com.piesocket.channels.misc.PieSocketEvent
import com.piesocket.channels.misc.PieSocketEventListener
import com.piesocket.channels.misc.PieSocketOptions
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import retrofit2.Retrofit


@AndroidEntryPoint
class ButtonDashboardActivity : WebsiteLoggedInActivity() {

    lateinit var bettingRetrofit: Retrofit
    lateinit var bettingApi: ButtonRetrofitInt

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP -> onVolumeUpClicked()

            KeyEvent.KEYCODE_VOLUME_DOWN -> onVolumeDownClicked()

            else -> super.onKeyDown(keyCode, event)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_button_dashboard)



        bettingRetrofit = ButtonRetrofit.getBettingClient(this@ButtonDashboardActivity)
        bettingApi = bettingRetrofit.create(ButtonRetrofitInt::class.java)

        viv(R.id.button_1)?.setOnClickListener { onVolumeUpClicked() }

        viv(R.id.fab_logout)?.setOnClickListener {
            userLogout()
        }


        val options = PieSocketOptions()
        options.clusterId = "free.blr2"
        options.apiKey = "OlXuehMdXU5yhzl6XTPhVilYutT3fljW8Y7BGCaT"

        val piesocket = PieSocket(options)
        val channels = PREF_APP_OUR_PILOTS.value()?.split(',')?.map {
            piesocket.join(it)
        }

//        {"event":"bepilot:button:saveData","data":{"betDetails":"[{\"orderType\":\"LIMIT\",\"selectionId\":2780,\"handicap\":0.0,\"side\":\"BACK\",\"limitOrder\":{\"size\":100.0,\"price\":1.01,\"persistenceType\":\"PERSIST\",\"minFillSize\":100.0}}]","sessionId":"","side":"BACK","marketId":"1.229933975","userId":"james2929p@gmail.com"}}

//        """
//            {"betDetails":"[{\"orderType\":\"LIMIT\",\"selectionId\":2780,\"handicap\":0.0,\"side\":\"BACK\",\"limitOrder\":{\"size\":1.0,\"price\":1.01,\"persistenceType\":\"PERSIST\",\"minFillSize\":100.0}}]","sessionId":"","side":"BACK","marketId":"1.229933975","userId":"james2929p@gmail.com"}
//        """.trimIndent().persist(PREF_WEBSITE_SAVE_DATA)


        channels?.forEach {
            it.listen("*", object : PieSocketEventListener() {
                override fun handleEvent(event: PieSocketEvent) {
                    log("handleEvent: event = $event")
                    when (event.event) {
                        "betpilot:button:data" -> processButtonData(event.data)
                    }
                }
            })

        }


    }


    private fun processButtonData(data: String?) {
        data ?: return

        val json = Gson().fromJson(data, JsonObject::class.java)

        //VolumeUp
        val volumeUpObject = json.getAsJsonPrimitive("volumeUp").asJsonObject

        val volumeUpAction = volumeUpObject.getAsJsonPrimitive("action").asString

        when (volumeUpAction) {
            "save" -> {
                val volumeUpPayload = volumeUpObject.getAsJsonPrimitive("payload").asString
                volumeUpPayload.persist(PREF_BUTTON_VOLUME_UP_PAYLOAD)

            }
        }

        //VolumeDown
        val volumeDownObject = json.getAsJsonPrimitive("volumeDown").asJsonObject

        val volumeDownAction = volumeDownObject.getAsJsonPrimitive("action").asString

        when (volumeDownAction) {
            "save" -> {
                val volumeUpPayload = volumeUpObject.getAsJsonPrimitive("payload").asString
                volumeUpPayload.persist(PREF_BUTTON_VOLUME_DOWN_PAYLOAD)
            }
        }


    }

    private fun onButtonOneClicked(): Boolean {
        log("onButtonOneClicked() called")
        lifecycleScope.launch(ioDispatcher) {
            traceCatching {

                val saveData = PREF_WEBSITE_SAVE_DATA.value() ?: return@launch

                val json = Gson().fromJson(saveData, JsonObject::class.java)

                val betDetailsString = json.getAsJsonPrimitive("betDetails").asString

                val betDetailsArray = Gson().fromJson(betDetailsString, JsonArray::class.java)

                val marketId = json.getAsJsonPrimitive("marketId").asString


//                val limitOrderJson = JsonObject().apply {
//                    addProperty("size", "")
//                    addProperty("price", "")
//                    addProperty("persistenceType", "")
//                }

//                val instructionsObj = JsonObject().apply {
//                    addProperty("selectionId", "")
//                    addProperty("handicap", "")
//                    addProperty("side", "")
//                    addProperty("orderType", "")
//                    add("limitOrder", limitOrderJson)
//                }
//                val instructionsArray = JsonArray().apply {
//                    add(instructionsObj)
//                }
                val paramsObj = JsonObject().apply {
                    addProperty("marketId", marketId)
                    add("instructions", betDetailsArray)
                }
                val payloadObj = JsonObject().apply {
                    addProperty("jsonrpc", "2.0")
                    addProperty("method", "SportsAPING/v1.0/placeOrders")
                    add("params", paramsObj)
                    addProperty("id", 1)
                }
                val payload = JsonArray().apply {
                    add(payloadObj)
                }

                //                {"betDetails":"[{\"orderType\":\"LIMIT\",\"selectionId\":2780,\"handicap\":0.0,\"side\":\"BACK\",\"limitOrder\":{\"size\":1.0,\"price\":1.01,\"persistenceType\":\"PERSIST\",\"minFillSize\":1.0}}]","sessionId":"","side":"BACK","marketId":"1.229933975","userId":"james2929p@gmail.com"}


                println(payload)


                val res =
                    bettingApi.bettingRPC(
                        appKey = BETFAIR_APPKEY,
                        sessionToken = PREF_WEBSITE_TOKEN.value()!!,
                        payload = payload,
                        contentType = "application/json-rpc"
                    )

//                [
//                    {
//                        "jsonrpc": "2.0",
//                        "result": {
//                        "status": "SUCCESS",
//                        "marketId": "1.229933975",
//                        "instructionReports": [
//                        {
//                            "status": "SUCCESS",
//                            "instruction": {
//                            "selectionId": 2780,
//                            "handicap": 0.0,
//                            "limitOrder": {
//                            "size": 1.0,
//                            "price": 1.01,
//                            "persistenceType": "PERSIST"
//                        },
//                            "orderType": "LIMIT",
//                            "side": "BACK"
//                        },
//                            "betId": "352302800669",
//                            "placedDate": "2024-06-21T11:46:45.000Z",
//                            "averagePriceMatched": 1.92,
//                            "sizeMatched": 1.0,
//                            "orderStatus": "EXECUTION_COMPLETE"
//                        }
//                        ]
//                    },
//                        "id": 1
//                    }
//                ]

                println(res.toString())

                val instructionReport = res
                    .get(0).asJsonObject
                    .get("result").asJsonObject
                    .get("instructionReports").asJsonArray
                    .get(0).asJsonObject

                val status = instructionReport.get("status").asString

                val betId = instructionReport.get("betId").asString

                val placedDate = instructionReport.get("placedDate").asString

                val instruction = instructionReport.get("instruction").asJsonObject

                val side = instruction.get("side").asString
                val size = instruction.get("limitOrder").asJsonObject.get("size").asString

                println(status)
                println(betId)
                println(placedDate)
                println(side)
                println(size)


                if (status == "SUCCESS") {
                    withMain { showSToast("Bet Placed Successfully\n$side\n$size") }
                }
            }

        }

        return true;

    }

    private fun onVolumeUpClicked(): Boolean {
        log("onVolumeUpClicked() called")
        lifecycleScope.launch(ioDispatcher) {
            traceCatching {

                val volumeUpPayload = PREF_BUTTON_VOLUME_UP_PAYLOAD.value() ?: return@launch

                val payload = Gson().fromJson(volumeUpPayload, JsonArray::class.java)

//                val limitOrderJson = JsonObject().apply {
//                    addProperty("size", "")
//                    addProperty("price", "")
//                    addProperty("persistenceType", "")
//                }

//                val instructionsObj = JsonObject().apply {
//                    addProperty("selectionId", "")
//                    addProperty("handicap", "")
//                    addProperty("side", "")
//                    addProperty("orderType", "")
//                    add("limitOrder", limitOrderJson)
//                }
//                val instructionsArray = JsonArray().apply {
//                    add(instructionsObj)
//                }
//                val paramsObj = JsonObject().apply {
//                    addProperty("marketId", marketId)
//                    add("instructions", betDetailsArray)
//                }
//                val payloadObj = JsonObject().apply {
//                    addProperty("jsonrpc", "2.0")
//                    addProperty("method", "SportsAPING/v1.0/placeOrders")
//                    add("params", paramsObj)
//                    addProperty("id", 1)
//                }
//                val payload = JsonArray().apply {
//                    add(payloadObj)
//                }
//
//                //                {"betDetails":"[{\"orderType\":\"LIMIT\",\"selectionId\":2780,\"handicap\":0.0,\"side\":\"BACK\",\"limitOrder\":{\"size\":1.0,\"price\":1.01,\"persistenceType\":\"PERSIST\",\"minFillSize\":1.0}}]","sessionId":"","side":"BACK","marketId":"1.229933975","userId":"james2929p@gmail.com"}


                println(payload)


                val res =
                    bettingApi.bettingRPC(
                        appKey = BETFAIR_APPKEY,
                        sessionToken = PREF_WEBSITE_TOKEN.value()!!,
                        payload = payload,
                        contentType = "application/json-rpc"
                    )

//                [
//                    {
//                        "jsonrpc": "2.0",
//                        "result": {
//                        "status": "SUCCESS",
//                        "marketId": "1.229933975",
//                        "instructionReports": [
//                        {
//                            "status": "SUCCESS",
//                            "instruction": {
//                            "selectionId": 2780,
//                            "handicap": 0.0,
//                            "limitOrder": {
//                            "size": 1.0,
//                            "price": 1.01,
//                            "persistenceType": "PERSIST"
//                        },
//                            "orderType": "LIMIT",
//                            "side": "BACK"
//                        },
//                            "betId": "352302800669",
//                            "placedDate": "2024-06-21T11:46:45.000Z",
//                            "averagePriceMatched": 1.92,
//                            "sizeMatched": 1.0,
//                            "orderStatus": "EXECUTION_COMPLETE"
//                        }
//                        ]
//                    },
//                        "id": 1
//                    }
//                ]

                println(res.toString())

                val instructionReport = res
                    .get(0).asJsonObject
                    .get("result").asJsonObject
                    .get("instructionReports").asJsonArray
                    .get(0).asJsonObject

                val status = instructionReport.get("status").asString

                val betId = instructionReport.get("betId").asString

                val placedDate = instructionReport.get("placedDate").asString

                val instruction = instructionReport.get("instruction").asJsonObject

                val side = instruction.get("side").asString
                val size = instruction.get("limitOrder").asJsonObject.get("size").asString

                println(status)
                println(betId)
                println(placedDate)
                println(side)
                println(size)


                if (status == "SUCCESS") {
                    withMain { showSToast("Bet Placed Successfully\n$side\n$size") }
                }
            }

        }

        return true;

    }

    private fun onVolumeDownClicked(): Boolean {
        log("onVolumeDownClicked() called")
        lifecycleScope.launch(ioDispatcher) {
            traceCatching {

                val volumeDownPayload = PREF_BUTTON_VOLUME_DOWN_PAYLOAD.value() ?: return@launch

                val payload = Gson().fromJson(volumeDownPayload, JsonArray::class.java)

//                val limitOrderJson = JsonObject().apply {
//                    addProperty("size", "")
//                    addProperty("price", "")
//                    addProperty("persistenceType", "")
//                }

//                val instructionsObj = JsonObject().apply {
//                    addProperty("selectionId", "")
//                    addProperty("handicap", "")
//                    addProperty("side", "")
//                    addProperty("orderType", "")
//                    add("limitOrder", limitOrderJson)
//                }
//                val instructionsArray = JsonArray().apply {
//                    add(instructionsObj)
//                }
//                val paramsObj = JsonObject().apply {
//                    addProperty("marketId", marketId)
//                    add("instructions", betDetailsArray)
//                }
//                val payloadObj = JsonObject().apply {
//                    addProperty("jsonrpc", "2.0")
//                    addProperty("method", "SportsAPING/v1.0/placeOrders")
//                    add("params", paramsObj)
//                    addProperty("id", 1)
//                }
//                val payload = JsonArray().apply {
//                    add(payloadObj)
//                }
//
//                //                {"betDetails":"[{\"orderType\":\"LIMIT\",\"selectionId\":2780,\"handicap\":0.0,\"side\":\"BACK\",\"limitOrder\":{\"size\":1.0,\"price\":1.01,\"persistenceType\":\"PERSIST\",\"minFillSize\":1.0}}]","sessionId":"","side":"BACK","marketId":"1.229933975","userId":"james2929p@gmail.com"}


                println(payload)


                val res =
                    bettingApi.bettingRPC(
                        appKey = BETFAIR_APPKEY,
                        sessionToken = PREF_WEBSITE_TOKEN.value()!!,
                        payload = payload,
                        contentType = "application/json-rpc"
                    )

//                [
//                    {
//                        "jsonrpc": "2.0",
//                        "result": {
//                        "status": "SUCCESS",
//                        "marketId": "1.229933975",
//                        "instructionReports": [
//                        {
//                            "status": "SUCCESS",
//                            "instruction": {
//                            "selectionId": 2780,
//                            "handicap": 0.0,
//                            "limitOrder": {
//                            "size": 1.0,
//                            "price": 1.01,
//                            "persistenceType": "PERSIST"
//                        },
//                            "orderType": "LIMIT",
//                            "side": "BACK"
//                        },
//                            "betId": "352302800669",
//                            "placedDate": "2024-06-21T11:46:45.000Z",
//                            "averagePriceMatched": 1.92,
//                            "sizeMatched": 1.0,
//                            "orderStatus": "EXECUTION_COMPLETE"
//                        }
//                        ]
//                    },
//                        "id": 1
//                    }
//                ]

                println(res.toString())

                val instructionReport = res
                    .get(0).asJsonObject
                    .get("result").asJsonObject
                    .get("instructionReports").asJsonArray
                    .get(0).asJsonObject

                val status = instructionReport.get("status").asString

                val betId = instructionReport.get("betId").asString

                val placedDate = instructionReport.get("placedDate").asString

                val instruction = instructionReport.get("instruction").asJsonObject

                val side = instruction.get("side").asString
                val size = instruction.get("limitOrder").asJsonObject.get("size").asString

                println(status)
                println(betId)
                println(placedDate)
                println(side)
                println(size)


                if (status == "SUCCESS") {
                    withMain { showSToast("Bet Placed Successfully\n$side\n$size") }
                }
            }

        }

        return true;

    }

    private fun onButtonTwoClicked(): Boolean {
        return false
    }

    val loginButton
        get() = vid<MaterialButton>(R.id.login_button)


    val username
        get() = vid<EditText>(R.id.username)
    val password
        get() = vid<EditText>(R.id.password)

    override fun onStart() {
        super.onStart()
    }

}
