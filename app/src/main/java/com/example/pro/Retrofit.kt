/*
 * Created by ishaan on 12/07/23, 1:12 pm
 * Copyright (c) 2023 . All rights reserved by Bally's Corporation.
 * Last modified 11/07/23, 1:12 pm
 */

package com.example.pro

import com.example.betpilot.ENABLE_API_LOGS
import com.example.betpilot.KhatuExch
import com.example.pro.khatu.ADD_HEADERS
import com.example.pro.khatu.CONTENT_TYPE_JSON
import com.example.pro.khatu.headerInterceptor
import com.example.pro.khatu.models.GetMatchDetailPayload
import com.example.pro.khatu.models.KhatuCricketGetMatchDetailResponse
import com.example.pro.khatu.models.KhatuLoginPayload
import com.example.pro.khatu.models.KhatuLoginResponse
import com.example.pro.khatu.models.MarketWatchCricketResponse
import com.example.pro.khatu.models.PlaceMarketBetPayload
import com.example.pro.khatu.models.PlaceMarketBetResponse
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.flow.Flow
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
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
val khatuRepo : OnboardingRepo
    get() = OnboardingRepo(khatuApi)

/**
 * To be used for all the api calls
 */
val khatuApi : OnboardingApi
    get() = retrofit.create(OnboardingApi::class.java)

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
        }.build()

/**
 * Retrofit to be used throughout the application
 */
val retrofit : Retrofit
    get() = Retrofit.Builder()
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl(KhatuExch.URLR!!)
            .client(okHttpClient)
            .build()

class OnboardingRepo(val onboardingApi : OnboardingApi) {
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



interface OnboardingApi {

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
    suspend fun login(@Body body: KhatuLoginPayload) : Response<KhatuLoginResponse>


    @Headers("$ADD_HEADERS:$CONTENT_TYPE_JSON")
    @POST("match/marketWatch")
    suspend fun marketWatchCricket(@Body body: MarketWatchCricketPayload = MarketWatchCricketPayload()) : Response<MarketWatchCricketResponse>

    @Headers("$ADD_HEADERS:$CONTENT_TYPE_JSON")
    @POST("match/getMatchDetail")
    suspend fun cricketMatchDetail(@Body body: GetMatchDetailPayload) : Response<KhatuCricketGetMatchDetailResponse>

    @Headers("$ADD_HEADERS:$CONTENT_TYPE_JSON")
    @POST("bet/placeMarketBet")
    suspend fun placeMarketBet(@Body body: PlaceMarketBetPayload) : Response<PlaceMarketBetResponse>




}

data class MarketWatchCricketPayload(
    @SerializedName("sport_id")
    val sportId: String = "4",

    @SerializedName("is_cup")
    val is_cup: String = "0",

    @SerializedName("in_play_page")
    val in_play_page: Int = 1,
)

//data class GetMatchDetailPayload(
//    @SerializedName("sport_id")
//    val sportId: String = "4",
//
//    @SerializedName("in_play_page")
//    val password: Int = 1,
//
//)

