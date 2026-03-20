package com.example.betpilot.manage

import com.example.betpilot.helpers.traceCatching
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

fun Instant.toUIDate(): String? = traceCatching {
    DateTimeFormatter.ofPattern("h:mm a, E, MMM d, yyyy")
        .withZone(ZoneId.systemDefault())
        .withLocale(Locale.US)
        .format(this)
}.getOrNull()

fun Instant.daysDiff() = ChronoUnit.DAYS.between(this, Instant.now())