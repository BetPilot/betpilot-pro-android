package com.example.betpilot.helpers.helpers

import android.app.Activity
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.IdRes
import androidx.appcompat.app.AppCompatDialog
import androidx.appcompat.widget.LinearLayoutCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView

fun View?.visible() = this?.run { visibility = View.VISIBLE }

fun View?.gone() = this?.run { visibility = View.GONE }

fun View.invisible() = apply { visibility = View.INVISIBLE }

fun Fragment.viv(@IdRes id: Int): View? = traceCatching {
    requireActivity().vid<View>(id)
}.getOrNull()

fun <T : View?> Activity.vid(@IdRes id: Int): T? = traceCatching {
    findViewById<T>(id)
}.getOrNull()
