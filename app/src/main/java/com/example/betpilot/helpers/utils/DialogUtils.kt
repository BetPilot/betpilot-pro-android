package com.example.betpilot.helpers.utils

import android.content.Context
import android.content.DialogInterface
import com.google.android.material.dialog.MaterialAlertDialogBuilder

fun Context.showAlertDialog(
    title: String,
    message: String? = null,
    positiveButton: String,
    positiveButtonClickListener: DialogInterface.OnClickListener? = null,
    negativeButton: String? = null,
    negativeButtonClickListener: DialogInterface.OnClickListener? = null,
) = MaterialAlertDialogBuilder(this)
    .setTitle(title)
    .setPositiveButton(positiveButton, positiveButtonClickListener)
    .setNegativeButton(negativeButton, negativeButtonClickListener)
    .show()