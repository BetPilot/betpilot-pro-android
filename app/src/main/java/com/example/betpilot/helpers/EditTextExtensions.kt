package com.example.betpilot.helpers

fun parseIgnorePatterns(patterns: String): List<String> {
    return patterns.trim().split(",").filter {
        it.trim().isNotEmpty()
    }.map {
        it.trim()
    }
}