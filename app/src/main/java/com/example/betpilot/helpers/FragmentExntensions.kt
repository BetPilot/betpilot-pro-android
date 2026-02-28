package com.example.betpilot.helpers

import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

fun Fragment.navAction(resId: Int) = findNavController().navigate(resId)

fun Fragment.navActionUp() = findNavController().navigateUp()

fun Fragment.showLToast(message: String) = context.showLToast(message)
fun Fragment.showLToast(resourceId: Int) = context.showLToast(resourceId)