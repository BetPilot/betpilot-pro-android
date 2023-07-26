package com.example.betpilot.helpers

import android.widget.EditText

fun EditText.input() = text.toString()

fun parseIgnorePatterns(patterns: String): List<String> {
    return patterns.trim().split(",").filter {
        it.trim().length > 0
    }.map {
        it.trim()
    }
}