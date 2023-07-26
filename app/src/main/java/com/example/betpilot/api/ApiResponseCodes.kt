package com.example.betpilot.api

import io.ktor.client.statement.*
import io.ktor.http.*

enum class ApiResponseCodes(val code: Int) {

    UNKNOWN(-1),

    OK(200),

    REDIRECT(300),

    BAD_REQUEST(400),
    UNAUTHORIZED(401),
    FORBIDDEN(403),
    NOT_FOUND(404),

    SERVER_ERROR(500),
    SERIALIZATION_ERROR(599),

    UNKNOWN_HOST_EXCEPTION(900),
    SOCKET_TIMEOUT_EXCEPTION(901),

    RESPONSE_BODY_NULL(1000),
    NO_INTERNET(1001),
    DEFAULT(1010),

    FAILURE_RESPONSE(10000),
    OTP_INCORRECT(10091),
    LOGIN_FAILED_INCORRECT_PASSWORD(10101),


}

fun Int.toApiResponseCode() =
    ApiResponseCodes.values().find { it.code == this } ?: ApiResponseCodes.UNKNOWN


fun HttpStatusCode.toApiResponseCode() = value.toApiResponseCode()

fun HttpResponse.getApiResponseCode() = status.toApiResponseCode()
