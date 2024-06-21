package com.example.pro.button

import android.content.Context
import android.provider.Settings.Secure
import android.util.Base64
import com.example.betpilot.ENABLE_API_LOGS
import com.example.betpilot.KhatuExch
import com.example.betpilot.R
import com.example.betpilot.api.ApiResponseCodes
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
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import okhttp3.tls.HandshakeCertificates
import okhttp3.tls.HeldCertificate
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST
import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyStore
import java.security.PrivateKey
import java.security.SecureRandom
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.security.spec.PKCS8EncodedKeySpec
import java.util.concurrent.TimeUnit
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext

object ButtonRetrofit {

    private fun loadPrivateKey(): PrivateKey? {
        val encoded: ByteArray = Base64.decode(privateKeyString, Base64.DEFAULT)
        val keySpec = PKCS8EncodedKeySpec(encoded)
        val kf = KeyFactory.getInstance("RSA")
        return kf.generatePrivate(keySpec)
    }

    fun getClient(context: Context): Retrofit {

        val caFileInputStream = context.resources.openRawResource(R.raw.crt)

        val cf: CertificateFactory = CertificateFactory.getInstance("X.509")
        val x509Certificate: X509Certificate =
            cf.generateCertificate(caFileInputStream) as X509Certificate //1

        val keyPair = KeyPair(x509Certificate.publicKey, loadPrivateKey()) //2

        val handshakeCertificates: HandshakeCertificates = HandshakeCertificates.Builder()
            .addPlatformTrustedCertificates()
            .heldCertificate(HeldCertificate(keyPair, x509Certificate))
            .build() //3


//        val keyStore = KeyStore.getInstance("PKCS12")
//        keyStore.load(caFileInputStream, "test123".toCharArray())
//
//        val keyManagerFactory = KeyManagerFactory.getInstance("X509")
//        keyManagerFactory.init(keyStore, "test123".toCharArray())
//
//        val sslContext = SSLContext.getInstance("TLS")
//        sslContext.init(keyManagerFactory.keyManagers, null, SecureRandom())


        val okHttpClient = OkHttpClient.Builder().apply {
            sslSocketFactory(
                handshakeCertificates.sslSocketFactory(),
                handshakeCertificates.trustManager
            )
//            connectTimeout(100, TimeUnit.SECONDS)
//            readTimeout(100, TimeUnit.SECONDS)
//            writeTimeout(100, TimeUnit.SECONDS)
            addInterceptor(
                HttpLoggingInterceptor().apply {
                    setLevel(HttpLoggingInterceptor.Level.BODY)
                }
            )
        }.build()


        return Retrofit.Builder()
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl("https://identitysso-cert.betfair.com/")
            .client(okHttpClient)
            .build()
    }

    fun getBettingClient(context: Context): Retrofit {

        val caFileInputStream = context.resources.openRawResource(R.raw.crt)

        val cf: CertificateFactory = CertificateFactory.getInstance("X.509")
        val x509Certificate: X509Certificate =
            cf.generateCertificate(caFileInputStream) as X509Certificate //1

        val keyPair = KeyPair(x509Certificate.publicKey, loadPrivateKey()) //2

        val handshakeCertificates: HandshakeCertificates = HandshakeCertificates.Builder()
            .addPlatformTrustedCertificates()
            .heldCertificate(HeldCertificate(keyPair, x509Certificate))
            .build() //3


//        val keyStore = KeyStore.getInstance("PKCS12")
//        keyStore.load(caFileInputStream, "test123".toCharArray())
//
//        val keyManagerFactory = KeyManagerFactory.getInstance("X509")
//        keyManagerFactory.init(keyStore, "test123".toCharArray())
//
//        val sslContext = SSLContext.getInstance("TLS")
//        sslContext.init(keyManagerFactory.keyManagers, null, SecureRandom())


        val okHttpClient = OkHttpClient.Builder().apply {
            sslSocketFactory(
                handshakeCertificates.sslSocketFactory(),
                handshakeCertificates.trustManager
            )
//            connectTimeout(100, TimeUnit.SECONDS)
//            readTimeout(100, TimeUnit.SECONDS)
//            writeTimeout(100, TimeUnit.SECONDS)
            addInterceptor(
                HttpLoggingInterceptor().apply {
                    setLevel(HttpLoggingInterceptor.Level.BODY)
                }
            )
        }.build()


        return Retrofit.Builder()
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl("https://api.betfair.com/")
            .client(okHttpClient)
            .build()
    }


    val privateKeyString =
        "MIIEpAIBAAKCAQEAn1nolH5qkVDfYqIdh9kUlhwPPs6Rcyu1otjR2Sdqs4ko1/Aa7cF65JtclQ/0JHVE+NHMtnJIGkBU5QOnfjOzKWazozOL/zW3yMKVkpWWkqyOi7Ff7Jredxi8hnSQ+Q6GL2CbkMjAC+EdYuvWl01NdN77/7+IbXNcYL1FvtqjrWfMnUhdwfgDgQnWQGt6L5HNP+qn66z1nQBYgGQ1KGtw+ZqrobPs3kXvxXim8N4//41g6ycBoK2ZExbxX0O3874MQNYvKptk/rA1L05aLJM1AGKX1HbJikMkeMiKspQ2SRrMNNUisonCuyMRjgcafwykE9/AlWKYJPYRPMwwzO6dWQIDAQABAoIBAHQ6phQ5qQ1ZSbatvJBr3EIpMU2Eaj7xMMkZEOctgvx1HN90eI/Wwgag84SeYFt/VdGPZZvl+4V6SvHIGpFIsHOQP5LYdFKwId9DXsnOZkeRqV9m/yqbQ4zm9Au2Vk/zMhi4hH+0ja+cgUy37IvrjIWkZ3aBg8chj83YAFlXLG+70XABI6tLRvKHcD9igrRMydfnighGcgyyTKWH/jHz4UxSe/cxud26HpnizQab9M0SgjRa0VnErBBSmv0Bob/V1+t93BPdrsiGEZKHchbiRZtm8/mWpkBFw0QpwkWY1vA52hnFZKX0zuZR8ogEjYg5PzrDphzm22OeTDWWPSQetckCgYEA0suf38oozttb0r/AxghqJddY9qPNBpoWJcJiixL5iV9pNr9d/oFSUd9gdQl8IzYB6mcduLo/oIib/xlbSUGYd7vsimrj3RTRbl4CiLdJMk/9xfrGzYlYvm9F/R9NB5kGpZXx8fp9cVdVcqEHFtYsSwRLDSQ+MUi88w9igVyhpfcCgYEAwYYRkTaMaVh5T+jN6OkGI5Ceys5C3jXtwfqzkrPIc85mJwSZ8HchB27KIR+DeBz5q7ZBA8/fVdv2/g6dfslTxwDDbfbhCu10K8kYz1BxHPmnLUD6wfeeV+N1pOVyG8yDBGFNg8C/jHcA0ybt4hvwV5UsLgZRVQ5ntgPXdPdawy8CgYEAkrsA/3MmMs+IvEuT8YVb9hlPqOdeSRErB3+mvq4nmxMaFuzgjc8RMUJvTyiaC5yFetfqXXLv5VwSUmEhJP4PFpFuVu+Oy465Nb0kwGvs/KOnv48PoXTQnEayjj6ijP5dHRgiAVFezm1/Yjpqx9+vl0xWvcATtpSuSfbUl72WHAMCgYA/X/5kxa5Z2WVw69Zyzcz63KOD2uQ/DP4dplIkWsfsVM1TPciD3R9t5bRAAKf3L9X7i6Xi77I91dke/f5JxPiwlOlrG4w7HeQLasG7Mqa4THGY+kykNMkgExc1twYVYHYPeyX9XaPdBiO5AmiowWmF5Q4gzGTaK+t+yedHILISdQKBgQCyI/8qZ2yg9F1yp6IzU3GdWfzTKFkX9tjiBz8C5+/ObMB1XHEu9oWhcicCQBaNCUgkY32wtNFQuYkHXxIFJEJvzlRf2KC//dAmDSrP0ok0Oz/JTybxJcgoGrv+VNrckzLWHd1w5CaH3oRqKrePRHQvABWoGhhWsEeZCuIU0sHvkQ==".trimIndent()


}

interface ButtonRetrofitInt {
    @FormUrlEncoded
    @POST("/api/certlogin")
    suspend fun login(
        @Header("X-Application") appKey: String,
        @Field("username") username: String,
        @Field("password") password: String
    ): JsonObject

    @FormUrlEncoded
    @POST("/exchange/betting/rest/v1.0/")
    suspend fun betting(
        @Header("X-Application") appKey: String,
        @Field("username") username: String,
        @Field("password") password: String
    ): JsonObject

    @POST("/exchange/betting/json-rpc/v1")
    suspend fun bettingRPC(
        @Header("X-Application") appKey: String,
        @Header("X-Authentication") sessionToken: String,
        @Header("Content-Type") contentType: String,
        @Body payload: JsonArray
    ): JsonArray

//    @POST("")
//    suspend fun placeBet()
}



