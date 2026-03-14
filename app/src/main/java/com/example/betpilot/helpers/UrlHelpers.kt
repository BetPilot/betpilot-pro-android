package com.example.betpilot.helpers


fun String.originOnly() =
    this
        .removePrefix("https://")
        .removePrefix("http://")
        .removeSuffix("/")

fun String.sanitizedDomain() = "https://" + originOnly()