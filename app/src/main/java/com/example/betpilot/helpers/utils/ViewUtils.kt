package com.example.betpilot.helpers.utils

import android.view.View
import com.example.betpilot.helpers.showLToast

fun View.toastOnLongPress(text: String) = setOnLongClickListener {
    it.context.showLToast(text)
    true
}