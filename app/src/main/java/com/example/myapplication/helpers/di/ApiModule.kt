package com.example.myapplication.helpers.di

import android.content.SharedPreferences
import android.util.Log
import com.example.myapplication.api.ApiResponseCodes
import com.example.myapplication.api.toApiResponseCode
import com.example.myapplication.constant.Backend
import com.example.myapplication.constant.ENABLE_API_LOGS
import com.example.myapplication.data.LoginDataSource
import com.example.myapplication.data.LoginRepository
import com.example.myapplication.data.RoomDataSource
import com.example.myapplication.data.RoomRepository
import com.example.myapplication.helpers.MLog
import com.example.myapplication.ui.login.clearAll
import com.example.myapplication.ui.login.putLoggedInUserView
import com.example.myapplication.ui.login.removeLoggedInUserView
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
    fun provideKtorHttpClient(prefs: SharedPreferences) = HttpClient(Android) {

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
            onResponse { response ->
                response.status.value.let {
                    when (it.toApiResponseCode()) {
                        ApiResponseCodes.FORBIDDEN -> onTokenExpired(prefs)
                        else -> {}
                    }
                }
            }
        }

        install(DefaultRequest) {
            host = Backend.URL
            port = Backend.PORT
            contentType(ContentType.Application.Json)
        }
    }

    private fun onTokenExpired(prefs: SharedPreferences) {
        prefs.removeLoggedInUserView()
    }

}