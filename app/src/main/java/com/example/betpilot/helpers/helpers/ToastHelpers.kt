package com.example.betpilot.helpers.helpers

import android.content.Context
import android.widget.Toast
import androidx.fragment.app.Fragment

/**
 * Helper function to show toast for supplied string
 *
 * @author ishaan.kumar@tothenew.com
 * */
fun Context.showSToast(s : String) = showToast(s, Toast.LENGTH_SHORT)

fun Context.showSToast(i : Int) = showToast(i, Toast.LENGTH_SHORT)

fun Context.showToast(s : String, type : Int) =
        Toast.makeText(this, s, type).apply { show() }

fun Context.showToast(i : Int, type : Int) =
        Toast.makeText(this, i, type).apply { show() }

fun Fragment.showSToast(s : String) = requireContext().showSToast(s)

fun Fragment.showSToast(i : Int) = requireContext().showSToast(i)