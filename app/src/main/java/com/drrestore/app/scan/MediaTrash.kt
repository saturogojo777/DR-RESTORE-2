package com.drrestore.app.scan

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore

/**
 * Items in the system trash ("Recently deleted", Android 11+). MediaStore hides
 * them by default; QUERY_ARG_MATCH_TRASHED = MATCH_ONLY returns only them.
 * This needs All files access to see rows created by other apps.
 *
 * Returns an empty list on older Android or when the provider refuses the query.
 */
object MediaTrash {

    data class Row(
        val path: String,
        val name: String,
        val size: Long,
        val modifiedMillis: Long
    )

    @SuppressLint("InlinedApi")
    fun rows(context: Context): List<Row> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return emptyList()
        val collection = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL)
        val projection = arrayOf(
            MediaStore.MediaColumns.DATA,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.SIZE,
            MediaStore.MediaColumns.DATE_MODIFIED
        )
        val args = Bundle().apply {
            putInt(MediaStore.QUERY_ARG_MATCH_TRASHED, MediaStore.MATCH_ONLY)
        }
        val out = ArrayList<Row>()
        try {
            context.contentResolver.query(collection, projection, args, null)?.use { c ->
                val iData = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DATA)
                val iName = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
                val iSize = c.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
                val iMod = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_MODIFIED)
                while (c.moveToNext()) {
                    val path = c.getString(iData) ?: continue
                    out += Row(
                        path = path,
                        name = c.getString(iName) ?: path.substringAfterLast('/'),
                        size = c.getLong(iSize),
                        // MediaStore stores seconds; the scanner uses milliseconds.
                        modifiedMillis = c.getLong(iMod) * 1000L
                    )
                }
            }
        } catch (ignored: RuntimeException) {
            // Vendor providers sometimes throw. The folder walk still runs.
            return emptyList()
        }
        return out
    }
}
