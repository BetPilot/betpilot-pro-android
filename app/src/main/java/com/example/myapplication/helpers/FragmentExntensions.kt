package com.example.myapplication.helpers

import android.content.Context
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavDirections
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

fun Fragment.navAction(resId: Int) = findNavController().navigate(resId)

fun Fragment.navAction(direction: NavDirections) = findNavController().navigate(direction)

fun Fragment.navAction(resId: Int, args: Bundle?) =
    findNavController().navigate(resId, args, null)

fun Fragment.navActionUp() = findNavController().navigateUp()

fun Fragment.ls(block: suspend CoroutineScope.() -> Unit) =
    lifecycleScope.launch {
        block.invoke(this)
    }

//fun Fragment.showErrorDialog(
//    exception: Exception = RuntimeException(serverError)
//): AlertDialog {
//    return MaterialAlertDialogBuilder(requireContext())
//        .setTitle(serverError)
//        .setMessage(apiError)
//        .setNegativeButton("Go Back") { _, _ ->
//            navActionUp()
//        }
//        .setPositiveButton("Details") { _, _ ->
//            navActionUp()
//            requireContext().showDetailsDialog(exception)
//        }
//        .setCancelable(false)
//        .show()
//}

fun Fragment.showLToast(message: String) = context.showLToast(message)
fun Fragment.showLToast(resourceId: Int) = context.showLToast(resourceId)
fun Fragment.showSToast(message: String) = context.showSToast(message)
fun Fragment.showSuccessToast() = showLToast("Success")
fun Fragment.showPaymentFailedToast() = showLToast("Payment Failed")

fun Fragment.hideKeyboard() {
    (requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager?)
        ?.hideSoftInputFromWindow(
            view?.rootView?.windowToken,
            0
        )
}


fun Fragment.navigateOrBackDialog(title: String, navigateTo: () -> Unit): AlertDialog {
    return MaterialAlertDialogBuilder(requireContext())
        .setTitle(title)
        .setNegativeButton("Go Back") { d, _ ->
            d.dismiss()
            navActionUp()
        }
        .setPositiveButton("Navigate Me") { d, _ ->
            d.dismiss()
            navigateTo.invoke()
        }
        .setOnCancelListener {
            it.dismiss()
            navActionUp()
        }
        .setCancelable(true)
        .show()
}

fun Fragment.newOrNothingDialog(title: String, navigateTo: () -> Unit): AlertDialog {
    return MaterialAlertDialogBuilder(requireContext())
        .setTitle(title)
        .setNegativeButton("Okay") { d, _ ->
            d.dismiss()
        }
        .setPositiveButton("New") { d, _ ->
            d.dismiss()
            navigateTo.invoke()
        }
        .setCancelable(true)
        .show()
}
