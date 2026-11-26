package com.pantrixui.android.components.chart.export

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import java.io.ByteArrayOutputStream

/** This picture as the bytes of a PNG file, written by Android's own writer of PNG. */
internal fun ImageBitmap.toPng(): ByteArray {
    val out = ByteArrayOutputStream()
    asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, BEST, out)
    return out.toByteArray()
}

/** A PNG loses nothing whatever it is told: the number is asked for all the same. */
private const val BEST = 100
