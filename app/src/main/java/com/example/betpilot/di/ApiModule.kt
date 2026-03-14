package com.example.betpilot.di

import android.util.Log
import com.example.betpilot.ENABLE_API_LOGS
import com.example.betpilot.FRC
import com.example.betpilot.apiUrl
import com.example.betpilot.helpers.originOnly
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.resources.Resources
import io.ktor.http.ContentType
import io.ktor.http.URLProtocol
import io.ktor.http.contentType
import io.ktor.serialization.gson.gson
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ApiModule {

    @Singleton
    @Provides
    fun provideKtorHttpClient() = HttpClient(Android) {

        install(Resources)

        install(ContentNegotiation) {
            gson {
                setPrettyPrinting()
                setLenient()
            }
        }

        expectSuccess = false

        engine {
            connectTimeout = 60_000
            socketTimeout = 60_000
        }

        install(Logging) {
            logger = object : Logger {
                override fun log(message: String) {
                    if (ENABLE_API_LOGS) {
                        Log.d("API =>", message)
                    }
                }
            }
            level = LogLevel.ALL
        }

        install(DefaultRequest) {
            url {
                protocol = URLProtocol.HTTPS
                host = FRC.apiUrl.originOnly()
                port = 443
            }
            contentType(ContentType.Application.Json)
        }
    }


}