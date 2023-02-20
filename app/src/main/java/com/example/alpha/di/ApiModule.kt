package com.example.alpha.di

import android.content.SharedPreferences
import com.example.alpha.Backend
import com.example.alpha.ENABLE_API_LOGS
import com.example.alpha.api.ApiResponseCodes.FORBIDDEN
import com.example.alpha.api.ApiResponseCodes.UNAUTHORIZED
import com.example.alpha.api.getApiResponseCode
import com.example.alpha.api.toApiResponseCode
import com.example.alpha.data.LoginDataSource
import com.example.alpha.data.LoginRepository
import com.example.alpha.data.RoomDataSource
import com.example.alpha.data.RoomRepository
import com.example.alpha.helpers.MLog
import com.example.alpha.ui.login.onLogout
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
            onResponse {
                when (it.getApiResponseCode()) {
                    FORBIDDEN, UNAUTHORIZED -> onTokenExpired(prefs)
                    else -> {}
                }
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

    private fun onTokenExpired(prefs: SharedPreferences) {
        prefs.onLogout()
    }

}