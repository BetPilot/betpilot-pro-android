package com.example.alpha.helpers.utils

import android.view.View
import com.example.alpha.helpers.showLToast

fun View.toastOnLongPress(text: String) = setOnLongClickListener {
    it.context.showLToast(text)
    true
}