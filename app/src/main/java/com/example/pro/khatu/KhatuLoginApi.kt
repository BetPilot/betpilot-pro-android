package com.example.pro.khatu

import com.ballyscorp.onboardingsdk.internal.helpers.traceCatching
import com.example.betpilot.Backend
import com.example.betpilot.ENABLE_API_LOGS
import com.example.betpilot.KhatuExch
import com.example.betpilot.api.ApiResponseCodes
import com.example.betpilot.api.getApiResponseCode
import com.example.betpilot.helpers.MLog
import com.example.pro.khatu.models.KhatuLoginPayload
import com.example.pro.khatu.models.KhatuLoginResponse
import com.example.pro.khatuApi
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.observer.ResponseObserver
import io.ktor.client.plugins.resources.Resources
import io.ktor.client.request.*
import io.ktor.http.ContentType
import io.ktor.http.URLProtocol
import io.ktor.http.contentType
import io.ktor.serialization.gson.gson
import java.lang.StringBuilder
import javax.inject.Inject

/**
 * Class that handles authentication w/ login credentials and retrieves user information.
 */
class KhatuLoginApi @Inject constructor() {

    private val client: HttpClient = HttpClient(Android) {

        install(Resources)

        install(ContentNegotiation) {
            gson {
                setPrettyPrinting()
                setLenient()
            }
        }

        expectSuccess = true

        engine {
            connectTimeout = Backend.TIME_OUT
            socketTimeout = Backend.TIME_OUT
        }

        install(Logging) {
            logger = object : Logger {
                override fun log(message: String) {
                    if (!ENABLE_API_LOGS) return

                    MLog.d("API =>", message)
                }
            }
            level = LogLevel.ALL
        }

        install(ResponseObserver) {
            onResponse {
                when (it.getApiResponseCode()) {
                    ApiResponseCodes.FORBIDDEN,
                    ApiResponseCodes.UNAUTHORIZED,
                    -> {
//                        sessionManager.onTokenExpired()
                    }

                    else -> {}
                }
            }
        }

        install(DefaultRequest) {
            url {
                protocol = URLProtocol.HTTPS
                host = KhatuExch.URL
                port = KhatuExch.PORT
            }
            contentType(ContentType.Application.Json)
        }
    }

    suspend fun login(username: String, password: String) = traceCatching {
        client.post("user/login") {
            setBody(
                KhatuLoginPayload(
                    username = username,
                    password = password
                )
            )
        }.body<KhatuLoginResponse>()
    }

    suspend fun loginR(username: String, password: String) = traceCatching {
//        client.post("user/login") {
//            setBody(
//                KhatuLoginPayload(
//                    username = username,
//                    password = password
//                )
//            )
//        }.body<KhatuLoginResponse>()

        khatuApi.login(
            KhatuLoginPayload(
                username = username,
                password = password
            )
        ).body()!!
    }
}

fun List<Pair<String, String>>.toJson(): String {
    var result = StringBuilder()

    result.append("{")

    forEach { pair ->
        result.append("\"${pair.first}\":\"${pair.second}\"")
    }

    result.append("}")

    return result.toString()
}