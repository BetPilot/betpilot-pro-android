/*
 * Created by rupeshmishra on 20/07/23, 9:08 pm
 * Copyright (c) 2023 . All rights reserved by Bally's Corporation.
 * Last modified 20/07/23, 9:08 pm
 */

package com.ballyscorp.onboardingsdk.internal.helpers

import android.content.Context
import android.content.DialogInterface.OnClickListener
import androidx.appcompat.app.AlertDialog

fun Context.showAlert(title : String,
                       message : String,
                       positiveButton : String,
                       positiveButtonClickListener : OnClickListener? = null,
                       negativeButton : String? = null,
                       negativeButtonClickListener : OnClickListener? = null) {
    // Create the object of AlertDialog Builder class
    val builder : AlertDialog.Builder = AlertDialog.Builder(this)
    
    // Set the message show for the Alert time
    builder.setMessage(message)
    
    // Set Alert Title
    builder.setTitle(title)
    
    // Set Cancelable false for when the user clicks on the outside the Dialog Box then it will remain show
    builder.setCancelable(false)
    
    if(positiveButtonClickListener != null){
        // Set the positive button with yes name Lambda OnClickListener method is use of DialogInterface interface.
        builder.setPositiveButton(positiveButton, positiveButtonClickListener)
    }
    
    if(negativeButtonClickListener != null){
        // Set the Negative button with No name Lambda OnClickListener method is use of DialogInterface interface.
        builder.setNegativeButton(negativeButton, negativeButtonClickListener)
    }
    
    // Create the Alert dialog
    val alertDialog : AlertDialog = builder.create()
    // Show the Alert Dialog box
    alertDialog.show()
}