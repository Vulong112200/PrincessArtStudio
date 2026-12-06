package com.kidart.princess.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Shared bounded cache for small images (icons, stickers, thumbnails). Big canvases never go here. */
object ImageCache {
    private val cache = object : LruCache<String, Bitmap>(24 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap) = value.byteCount
    }

    fun get(key: String): Bitmap? = cache.get(key)

    /** Decodes an asset path or an absolute file path (prefix "file:", optional "#version" suffix to bust the cache), downsampled to about [maxPx]. */
    fun load(context: Context, key: String, maxPx: Int): Bitmap? {
        cache.get(key)?.let { return it }
        val bmp = runCatching {
            if (key.startsWith("file:")) decodeFile(File(key.removePrefix("file:").substringBefore('#')), maxPx)
            else context.assets.open(key).use { BitmapFactory.decodeStream(it) }
        }.getOrNull() ?: return null
        cache.put(key, bmp)
        return bmp
    }

    fun evict(prefix: String) = cache.snapshot().keys.filter { it.startsWith(prefix) }.forEach { cache.remove(it) }

    fun decodeFile(f: File, maxPx: Int): Bitmap? {
        val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(f.path, o)
        if (o.outWidth <= 0) return null
        var s = 1
        while (maxOf(o.outWidth, o.outHeight) / (s * 2) >= maxPx) s *= 2
        return BitmapFactory.decodeFile(f.path, BitmapFactory.Options().apply { inSampleSize = s })
    }
}

@Composable
fun rememberImage(key: String?, maxPx: Int = 512): ImageBitmap? {
    val context = LocalContext.current
    val img by produceState<ImageBitmap?>(ImageCache.get(key ?: "")?.asImageBitmap(), key) {
        // Always reassign: when key changes, value still holds the previous key's image.
        value = key?.let { k -> ImageCache.get(k)?.asImageBitmap() ?: withContext(Dispatchers.IO) { ImageCache.load(context, k, maxPx)?.asImageBitmap() } }
    }
    return img
}

/** Asset image (e.g. "stickers/ocean/fish.webp"); empty box until loaded. */
@Composable
fun Pic(key: String?, modifier: Modifier = Modifier, contentDescription: String? = null, maxPx: Int = 512) {
    val img = rememberImage(key, maxPx)
    if (img != null) Image(img, contentDescription, modifier, contentScale = ContentScale.Fit)
    else Box(modifier)
}
