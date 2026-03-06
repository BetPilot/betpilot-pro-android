package com.example.betpilot.helpers

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast

//Context Extension Functions
fun Context?.showSToast(s: String) = showToast(s, Toast.LENGTH_SHORT)

fun Context?.showLToast(s: String) = showToast(s, Toast.LENGTH_LONG)

fun Context?.showLToast(i: Int) = showToast(i, Toast.LENGTH_LONG)

fun Context?.showToast(s: String, type: Int) =
    this?.applicationContext?.let { Toast.makeText(it, s, type).apply { show() } }

fun Context?.showToast(i: Int, type: Int) =
    this?.applicationContext?.let { Toast.makeText(it, i, type).apply { show() } }

fun <T> Context.openScreen(java: Class<T>, extras: Bundle? = null) =
    openScreen(Intent(this, java).apply { extras?.let { putExtras(it) } })

fun Context.openScreen(intent: Intent) =
    this.startActivity(intent)
