package com.example.betpilot.di

import android.util.Log
import com.example.betpilot.Backend
import com.example.betpilot.ENABLE_API_LOGS
import com.example.betpilot.api.ApiResponseCodes.FORBIDDEN
import com.example.betpilot.api.ApiResponseCodes.UNAUTHORIZED
import com.example.betpilot.api.getApiResponseCode
import com.example.betpilot.data.LoginDataSource
import com.example.betpilot.data.LoginRepository
import com.example.betpilot.data.RoomDataSource
import com.example.betpilot.data.RoomRepository
import com.example.betpilot.helpers.MLog
import com.example.betpilot.helpers.helpers.log
import com.example.betpilot.helpers.helpers.logDebug
import com.example.betpilot.managers.SessionManager
import com.example.betpilot.state.PREF_APP_OUR_PILOT
import com.example.betpilot.state.PREF_APP_PASSWORD
import com.example.betpilot.state.PREF_APP_ROLE
import com.example.betpilot.state.PREF_APP_TOKEN
import com.example.betpilot.state.PREF_APP_USERNAME
import com.example.pro.khatu.clearPref
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.plugins.observer.*
import io.ktor.client.plugins.resources.*
import io.ktor.http.*
import io.ktor.serialization.gson.*
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ApiModule {

    @Singleton
    @Provides
    fun provideLoginRepository(loginDataSource: LoginDataSource) = LoginRepository(loginDataSource)

    @Singleton
    @Provides
    fun provideLoginDataSource(client: HttpClient) = LoginDataSource(client)

    @Singleton
    @Provides
    fun provideRoomRepository(roomDataSource: RoomDataSource) = RoomRepository(roomDataSource)

    @Singleton
    @Provides
    fun provideRoomDataSource(client: HttpClient) = RoomDataSource(client)

    @Singleton
    @Provides
    fun provideKtorHttpClient(sessionManager: SessionManager) = HttpClient(Android) {

        install(Resources)

        install(ContentNegotiation) {
            gson {
                setPrettyPrinting()
                setLenient()
            }
        }

        expectSuccess = false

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
                logDebug( "provideKtorHttpClient() called with it = $it")
                when (it.getApiResponseCode()) {
                    FORBIDDEN, UNAUTHORIZED -> {
//                        sessionManager.onTokenExpired()
                    }
                    else -> {}
                }

//                if (!it.status.isSuccess()) {
//                    log("Response code is not success")
//                    PREF_APP_TOKEN.clearPref()
//                }
            }
        }

        install(DefaultRequest) {
            url {
                protocol = URLProtocol.HTTPS
                host = Backend.URL
                port = Backend.PORT
            }
            contentType(ContentType.Application.Json)
        }
    }


}