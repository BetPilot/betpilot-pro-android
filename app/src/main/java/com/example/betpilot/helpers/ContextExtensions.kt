package com.example.betpilot.helpers

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.provider.Settings
import android.widget.Toast
import com.ballyscorp.onboardingsdk.internal.helpers.mainDispatcher
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.withContext
import java.io.IOException

//Context Extension Functions
fun Context?.showSToast(s: String) = showToast(s, Toast.LENGTH_SHORT)
suspend fun Context?.showSToastM(s: String) =
    withContext(mainDispatcher) { showToast(s, Toast.LENGTH_SHORT) }

fun Context?.showSToast(i: Int) = showToast(i, Toast.LENGTH_SHORT)

fun Context?.showLToast(s: String) = showToast(s, Toast.LENGTH_LONG)

fun Context?.showLToast(i: Int) = showToast(i, Toast.LENGTH_LONG)

fun Context?.showToast(s: String, type: Int) =
    this?.applicationContext?.let { Toast.makeText(it, s, type).apply { show() } }

fun Context?.showToast(i: Int, type: Int) =
    this?.applicationContext?.let { Toast.makeText(it, i, type).apply { show() } }

fun Context.showError(errorCode: String, message: String, block: () -> Unit) =
    MaterialAlertDialogBuilder(this)
        .setTitle("[$errorCode] Error Occurred!")
        .setMessage(message)
        .setPositiveButton("OK") { _, _ ->
            block.invoke()
        }
        .setCancelable(false)
        .show()

fun Context.showDeviceError(errorCode: String, block: () -> Unit) =
    showError(errorCode, "Device Verification Failed", block)

fun <T> Context.openScreen(java: Class<T>, extras: Bundle? = null) =
    openScreen(Intent(this, java).apply { extras?.let { putExtras(it) } })

fun Context.openScreen(intent: Intent) =
    this.startActivity(intent)

fun Context.getFileName(uri: Uri): String? {
    return contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        cursor.moveToFirst()
        cursor.getString(nameIndex)
    }
}

//fun Context.showDetailsDialog(e: Exception): AlertDialog {
//    return MaterialAlertDialogBuilder(this)
//        .setTitle(serverError)
//        .setMessage("${e.message}\n${e.stackTrace.contentToString()}")
//        .setNegativeButton("Dismiss") { d, _ ->
//            d.dismiss()
//        }
//        .setCancelable(true)
//        .show()
//}


@Throws(IOException::class)
fun Context.readBytes(uri: Uri): ByteArray? =
    contentResolver.openInputStream(uri)?.buffered()?.use { it.readBytes() }

fun Context.isDebuggingEnabled() =
    Settings.Global.getInt(contentResolver, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) != 0

