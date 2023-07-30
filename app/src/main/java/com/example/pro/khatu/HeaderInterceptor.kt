/*
 * Created by ishaan on 12/07/23, 1:36 pm
 * Copyright (c) 2023 . All rights reserved by Bally's Corporation.
 * Last modified 11/07/23, 1:36 pm
 */

package com.example.pro.khatu

import com.example.betpilot.helpers.getToken
import com.example.betpilot.state.PREF_WEBSITE_TOKEN
import okhttp3.Interceptor
import okhttp3.Request

const val ADD_HEADERS = "ADD_HEADERS"

const val CONTENT_TYPE = "Content-Type"
const val CONTENT_TYPE_JSON = "application/json"

const val CONTENT_TYPE_BINARY = "application/octet-stream"
fun Request.Builder.contentType(value : String) = addHeader(CONTENT_TYPE, value)
fun Request.Builder.jsonContentType() = contentType(CONTENT_TYPE_JSON)
fun Request.Builder.binaryContentType() = contentType(CONTENT_TYPE_BINARY)

val headerInterceptor
    get() = Interceptor { chain : Interceptor.Chain ->
        chain.run {
            proceed(request().run {
                newBuilder()
                        .addHeaders(header(ADD_HEADERS))
                        .addAuthHeader()
                        .build()
            })
        }
    }

private fun Request.Builder.addAuthHeader() = run {
    PREF_WEBSITE_TOKEN.value()?.let { addHeader("authorization", "Bearer $it") }
    this
}

fun Request.Builder.addHeaders(headers : String?) = run {
    headers?.split(",")?.forEach { header ->
        when (header) {
            CONTENT_TYPE, CONTENT_TYPE_JSON -> jsonContentType()
            CONTENT_TYPE_BINARY -> binaryContentType()
        }
    }
    
    removeHeader(ADD_HEADERS)
}