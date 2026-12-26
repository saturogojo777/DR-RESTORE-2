package com.drrestore.app.ui.components

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File

/**
 * Decodes an image at most [maxDim] px on the long side, so large photos do not
 * run out of memory. Returns null when the file is not a decodable image.
 */
fun decodeSampled(file: File, maxDim: Int = 2048): ImageBitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) sample *= 2
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    return BitmapFactory.decodeFile(file.absolutePath, opts)?.asImageBitmap()
}

/** Small thumbnails for result lists. Keeps the most recent [CAPACITY] decoded images. */
object ThumbnailCache {

    private const val CAPACITY = 60
    private const val THUMB_PX = 256

    private val cache = LruCache<String, ImageBitmap>(CAPACITY)

    fun get(id: String, file: File): ImageBitmap? {
        cache.get(id)?.let { return it }
        val bitmap = decodeSampled(file, THUMB_PX) ?: return null
        cache.put(id, bitmap)
        return bitmap
    }
}
