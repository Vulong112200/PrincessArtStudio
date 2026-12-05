package com.kidart.princess.storage

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.io.InputStream
import java.io.OutputStream

/** Survives screen disposal, so "save on leave" finishes after the screen is gone. */
val AppScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

fun pngWriter(bmp: Bitmap): (OutputStream) -> Unit = { out -> bmp.compress(Bitmap.CompressFormat.PNG, 100, out) }

/** Decodes at full resolution, no density scaling (label maps must stay pixel-exact). */
fun decodeExact(input: InputStream, mutable: Boolean = false): Bitmap =
    BitmapFactory.decodeStream(input, null, BitmapFactory.Options().apply {
        inScaled = false
        inPreferredConfig = Bitmap.Config.ARGB_8888
        inMutable = mutable
    }) ?: error("cannot decode image")

/** Flattens layers onto a background color (for previews and exports). */
fun flatten(w: Int, h: Int, background: Int, vararg layers: Bitmap?): Bitmap {
    val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val c = Canvas(out)
    c.drawColor(background)
    val p = Paint(Paint.FILTER_BITMAP_FLAG)
    layers.forEach { b -> if (b != null) c.drawBitmap(b, null, android.graphics.Rect(0, 0, w, h), p) }
    return out
}
