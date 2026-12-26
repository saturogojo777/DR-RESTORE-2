package com.drrestore.app.scan

import android.annotation.SuppressLint
import android.content.Context
import android.provider.MediaStore

/**
 * Photos and videos that MediaStore lists as normal (not trashed) files:
 * the Gallery. MediaStore excludes trashed rows by default on Android 11+.
 *
 * Returns an empty list when the provider refuses the query or read access
 * is missing.
 */
object MediaGallery {

    data class Row(
        val path: String,
        val size: Long,
        val modifiedMillis: Long
    )

    /** Cap so a huge library cannot exhaust memory. */
    const val MAX_ROWS = 20_000

    @SuppressLint("InlinedApi")
    fun rows(context: Context): List<Row> {
        val collection = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL)
        val projection = arrayOf(
            MediaStore.MediaColumns.DATA,
            MediaStore.MediaColumns.SIZE,
            MediaStore.MediaColumns.DATE_MODIFIED
        )
        val selection = "${MediaStore.Files.FileColumns.MEDIA_TYPE} = ? OR " +
            "${MediaStore.Files.FileColumns.MEDIA_TYPE} = ?"
        val args = arrayOf(
            MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE.toString(),
            MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO.toString()
        )
        val out = ArrayList<Row>()
        try {
            context.contentResolver.query(
                collection,
                projection,
                selection,
                args,
                "${MediaStore.MediaColumns.DATE_MODIFIED} DESC"
            )?.use { c ->
                val iData = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DATA)
                val iSize = c.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
                val iMod = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_MODIFIED)
                while (c.moveToNext() && out.size < MAX_ROWS) {
                    val path = c.getString(iData) ?: continue
                    out += Row(
                        path = path,
                        size = c.getLong(iSize),
                        // MediaStore stores seconds; the scanner uses milliseconds.
                        modifiedMillis = c.getLong(iMod) * 1000L
                    )
                }
            }
        } catch (ignored: RuntimeException) {
            return emptyList()
        }
        return out
    }
}
