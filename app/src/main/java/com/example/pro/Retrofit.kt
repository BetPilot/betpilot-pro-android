package com.example.pro

import com.example.betpilot.ENABLE_API_LOGS
import com.example.betpilot.KhatuExch
import com.example.betpilot.api.ApiResponseCodes
import com.example.betpilot.helpers.helpers.ioDispatcher
import com.example.betpilot.helpers.helpers.log
import com.example.betpilot.helpers.helpers.logDebug
import com.example.betpilot.helpers.helpers.mainScope
import com.example.betpilot.helpers.helpers.traceCatching
import com.example.betpilot.models.KhatuBalanceEnquiryPayload
import com.example.betpilot.models.KhatuBalanceResponse
import com.example.betpilot.models.PlaceFancyBetPayload
import com.example.betpilot.models.api.KhatuBetBookPayload
import com.example.betpilot.models.api.KhatuBetBookResponse
import com.example.betpilot.state.PREF_WEBSITE_TOKEN
import com.example.pro.khatu.ADD_HEADERS
import com.example.pro.khatu.CONTENT_TYPE_JSON
import com.example.pro.khatu.clearPref
import com.example.pro.khatu.headerInterceptor
import com.example.pro.khatu.models.GetMatchDetailPayload
import com.example.pro.khatu.models.KhatuCricketGetMatchDetailResponse
import com.example.pro.khatu.models.KhatuLoginPayload
import com.example.pro.khatu.models.KhatuLoginResponse
import com.example.pro.khatu.models.MarketWatchCricketPayload
import com.example.pro.khatu.models.MarketWatchCricketResponse
import com.example.pro.khatu.models.PlaceMarketBetPayload
import com.example.pro.khatu.models.PlaceMarketBetResponse
import com.example.pro.khatu.value
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

/**
 * To be used for all the repo calls
 */
val khatuRepo: KhatuRepo
    get() = KhatuRepo(khatuApi)

/**
 * To be used for all the api calls
 */
val khatuApi: KhatuApi
    get() = retrofit.create(KhatuApi::class.java)

/**
 * OkHttp Client to be used to configure retrofit
 */
val okHttpClient
    get() =
        OkHttpClient.Builder().apply {
            connectTimeout(100, TimeUnit.SECONDS)
            readTimeout(100, TimeUnit.SECONDS)
            writeTimeout(100, TimeUnit.SECONDS)
            addInterceptor(headerInterceptor)
            if (ENABLE_API_LOGS) {
                addInterceptor(
                    HttpLoggingInterceptor().apply {
                        setLevel(HttpLoggingInterceptor.Level.BODY)
                    }
                )
            }
            addInterceptor(websiteSessionInterceptor)
        }.build()

val websiteSessionInterceptor: Interceptor
    get() {
        return Interceptor(
            fun(chain: Interceptor.Chain): okhttp3.Response {

                val res = chain.proceed(chain.request())
                when (res.code) {
                    ApiResponseCodes.FORBIDDEN.code,
                    ApiResponseCodes.UNAUTHORIZED.code,
                    -> {
                        PREF_WEBSITE_TOKEN.clearPref()
                    }

                    else -> {}
                }
                return res
            }
        )
    }

/**
 * Retrofit to be used throughout the application
 */
val retrofit: Retrofit
    get() = Retrofit.Builder()
        .addConverterFactory(GsonConverterFactory.create())
        .baseUrl(KhatuExch.URLR!!)
        .client(okHttpClient)
        .build()

class KhatuRepo(val khatuApi: KhatuApi) {
//    private suspend fun _scanId(frontImage : String, backImage : String) : Flow<> {
//
////        return traceCatching {
////            onboardingApi.scanid(ScanIdPayload(
////                    frontImage = frontImage,
////                    backImage = backImage
////            )).body()?.toScanIDResult()!!
////        }
//    }

}


interface KhatuApi {

    //    @Headers("$ADD_HEADERS:$CONTENT_TYPE_BINARY")
//    @PUT("upload")
//    suspend fun upload(@Body body: RequestBody) : Response<UploadDocumentResponseModel>
//
//    @Headers("Content-Type:image/png")
//    @PUT("upload")
//    suspend fun uploadCompat(@Body body: RequestBody) : Response<ResponseBody>
//
//
//    @Headers("$ADD_HEADERS:$CONTENT_TYPE_JSON")
//    @POST("scanid")
//    suspend fun scanid(@Body body: ScanIdPayload) : Response<ScanIdResponseModel>

    @Headers("$ADD_HEADERS:$CONTENT_TYPE_JSON")
    @POST("user/login")
    suspend fun login(@Body body: KhatuLoginPayload): Response<KhatuLoginResponse>


    @Headers("$ADD_HEADERS:$CONTENT_TYPE_JSON")
    @POST("match/marketWatch")
    suspend fun marketWatchCricket(@Body body: MarketWatchCricketPayload = MarketWatchCricketPayload()): Response<MarketWatchCricketResponse>

    @Headers("$ADD_HEADERS:$CONTENT_TYPE_JSON")
    @POST("match/getMatchDetail")
    suspend fun cricketMatchDetail(@Body body: GetMatchDetailPayload): Response<KhatuCricketGetMatchDetailResponse>

    @Headers("$ADD_HEADERS:$CONTENT_TYPE_JSON")
    @POST(MARKET_BET_ENDPOINT)
    suspend fun placeMarketBet(@Body body: PlaceMarketBetPayload): Response<PlaceMarketBetResponse>

    @Headers("$ADD_HEADERS:$CONTENT_TYPE_JSON")
    @POST(FANCY_BET_ENDPOINT)
    suspend fun placeFancyBet(@Body body: PlaceFancyBetPayload): Response<PlaceMarketBetResponse>

    @Headers("$ADD_HEADERS:$CONTENT_TYPE_JSON")
    @POST("user/getUserBalance")
    suspend fun balance(@Body body: KhatuBalanceEnquiryPayload = KhatuBalanceEnquiryPayload()): Response<KhatuBalanceResponse>


    @Headers("$ADD_HEADERS:$CONTENT_TYPE_JSON")
    @POST("bet/getMarketAndFancyBet")
    suspend fun betBook(@Body body: KhatuBetBookPayload = KhatuBetBookPayload()): Response<KhatuBetBookResponse>

}


val khatuBalance: MutableStateFlow<Double> = MutableStateFlow((-1F).toDouble())

var balanceEnquiryJob: Job? = null

fun startBalanceJob() {
    logDebug("balanceEnquiry() called")
    balanceEnquiryJob?.cancel()

    balanceEnquiryJob = mainScope.launch(ioDispatcher) {
        while (true) {

            traceCatching {
                if (isActive) {

                    if(PREF_WEBSITE_TOKEN.value() == null) {
                        log("ABORT! No Website Token Found")
                        return@traceCatching
                    }

                    val balance = khatuApi.balance().body()?.data?.free_chip!!

                    khatuBalance.emit(balance)
                }

            }


            delay(5000L)
        }
    }
}

const val MARKET_BET_ENDPOINT = "bet/placeMarketBet"
const val FANCY_BET_ENDPOINT = "bet/placeFancyBet"

//data class GetMatchDetailPayload(
//    @SerializedName("sport_id")
//    val sportId: String = "4",
//
//    @SerializedName("in_play_page")
//    val password: Int = 1,
//
//)

