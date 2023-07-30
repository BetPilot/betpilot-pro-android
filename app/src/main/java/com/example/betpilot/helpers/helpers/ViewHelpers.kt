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

fun View?.invisible() = this?.run { visibility = View.INVISIBLE }

val View.screenLocation
    get(): IntArray {
        val point = IntArray(2)
        getLocationOnScreen(point)
        return point
    }


fun <T : View?> Fragment.vid(@IdRes id: Int): T? = traceCatching {
    requireActivity().vid<T>(id)
}.getOrNull()

fun Fragment.viv(@IdRes id: Int): View? = traceCatching {
    requireActivity().vid<View>(id)
}.getOrNull()

fun <T : View?> Activity.vid(@IdRes id: Int): T? = traceCatching {
    findViewById<T>(id)
}.getOrNull()

fun Activity.villc(@IdRes id: Int): LinearLayoutCompat? = findViewById(id)

fun Activity.vib(@IdRes id: Int): Button? = traceCatching {
    findViewById<Button>(id)
}.getOrNull()

fun Activity.vir(@IdRes id: Int): RecyclerView? = traceCatching {
    findViewById<RecyclerView>(id)
}.getOrNull()

fun View.vir(@IdRes id: Int): RecyclerView? = findViewById(id)
fun View.vii(@IdRes id: Int): ImageView? = findViewById(id)
fun View.vit(@IdRes id: Int): TextView? = findViewById(id)

fun Activity.viv(@IdRes id: Int): View? = traceCatching {
    findViewById<View>(id)
}.getOrNull()

fun Activity.vit(@IdRes id: Int): TextView? = traceCatching {
    findViewById<TextView>(id)
}.getOrNull()

fun Activity.vii(@IdRes id: Int): ImageView? = traceCatching {
    findViewById<ImageView>(id)
}.getOrNull()

fun <T : View?> AppCompatDialog.vid(@IdRes id: Int): T? = traceCatching {
    findViewById<T>(id)
}.getOrNull()