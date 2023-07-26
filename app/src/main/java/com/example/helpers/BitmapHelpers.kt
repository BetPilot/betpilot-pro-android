package com.ballyscorp.onboardingsdk.internal.helpers

import android.app.Application
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Build.VERSION.SDK_INT
import android.os.Build.VERSION_CODES.Q
import android.os.Environment
import android.os.Environment.DIRECTORY_DCIM
import android.os.Environment.DIRECTORY_PICTURES
import android.provider.MediaStore
import android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI
import android.provider.MediaStore.MediaColumns.DISPLAY_NAME
import android.provider.MediaStore.MediaColumns.IS_PENDING
import android.provider.MediaStore.MediaColumns.MIME_TYPE
import android.provider.MediaStore.MediaColumns.RELATIVE_PATH
import android.view.View
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs

/**
 * This function gets the bitmap from uri using the contentResolver
 */
suspend fun Fragment.fetchBitmap(uri : Uri?) = traceCatching {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) ImageDecoder.decodeBitmap(
            ImageDecoder.createSource(
                    requireContext().contentResolver,
                    uri!!
            )
    )
    else MediaStore.Images.Media.getBitmap(requireContext().contentResolver, uri)
}.getOrNull()

/**
 * This function crops the bitmap taking parentView as full Bitmap size
 * and cropView to determine the crop area.
 *
 *
 * @author ishaan.kumar@tothenew.com
 * @param parentView : view taken as full bitmap
 * @param cropView : view taken as crop area
 */
suspend fun Bitmap.crop(parentView : View?, cropView : View?) = traceCatching {
    val startOffset = abs(cropView!!.screenLocation[0] - parentView!!.screenLocation[0])
    val topOffset = abs(cropView.screenLocation[1] - parentView.screenLocation[1])
    val xFactor = width.toFloat() / parentView.width
    val startOffsetPx = startOffset * xFactor
    val yFactor = height.toFloat() / parentView.height
    val topOffsetPx = topOffset * yFactor
    val cropPixelsX = cropView.width * xFactor
    val cropPixelsY = cropView.height * yFactor
    
    Bitmap.createBitmap(
            this,
            startOffsetPx.toInt(),
            topOffsetPx.toInt(),
            cropPixelsX.toInt(),
            cropPixelsY.toInt()
    )
}.getOrNull()

fun Bitmap.toByteArray() : ByteArray {
    val stream = ByteArrayOutputStream()
    compress(Bitmap.CompressFormat.PNG, 100, stream)
    return stream.toByteArray()
}
 fun Bitmap.saveAsPNG(applicationContext: Context, filename: String): Uri? = "$filename.png".let { name ->
    if (SDK_INT < Q) {
        @Suppress("DEPRECATION")
        val file = File(applicationContext.getExternalFilesDir(DIRECTORY_PICTURES), name)
        FileOutputStream(file).use { compress(Bitmap.CompressFormat.PNG, 100, it) }
        MediaScannerConnection.scanFile(applicationContext,
                arrayOf(file.absolutePath), null, null)
        return FileProvider.getUriForFile(applicationContext,
                "${ applicationContext.packageName }.provider", file)
    } else {
        val values = ContentValues().apply {
            put(DISPLAY_NAME, name)
            put(MIME_TYPE, "image/png")
            put(RELATIVE_PATH, DIRECTORY_DCIM)
            put(IS_PENDING, 1)
        }
        
        val resolver = applicationContext.contentResolver
        val uri = resolver.insert(EXTERNAL_CONTENT_URI, values)
        uri?.let { resolver.openOutputStream(it) }
                ?.use { compress(Bitmap.CompressFormat.PNG, 100, it) }
        
        values.clear()
        values.put(IS_PENDING, 0)
        uri?.also {
            resolver.update(it, values, null, null) }
        return uri
    }
}


