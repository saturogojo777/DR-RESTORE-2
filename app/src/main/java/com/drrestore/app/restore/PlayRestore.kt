package com.drrestore.app.restore

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.drrestore.app.scan.ScannedFile
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest

/**
 * Play edition restore. Android 10+ scoped storage does not let an app without
 * All-files access write plain paths, so copies go through MediaStore Downloads.
 *
 * Steps: insert a pending row, copy with a SHA-256, read the row back and compare,
 * then clear IS_PENDING. On any failure the new row is deleted. MediaStore gives a
 * unique display name, so nothing is overwritten.
 *
 * Reading the source still depends on what the OS allows for that file. Items
 * that cannot be read are reported as failed, with the reason.
 */
object PlayRestore {

    const val RELATIVE_PATH = "Download/DR-RESTORE/"

    fun restore(context: Context, item: ScannedFile): RestoreOutcome {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return RestoreOutcome(item.name, false, "Play edition restore needs Android 10 or newer")
        }
        val source = item.file
        if (!source.isFile || !source.canRead()) {
            return RestoreOutcome(item.name, false, "This file can't be read in the Play edition")
        }
        val resolver = context.contentResolver
        val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
        val pending = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, item.name)
            put(MediaStore.Downloads.RELATIVE_PATH, RELATIVE_PATH)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri: Uri = insertOrNull(resolver, collection, pending)
            ?: return RestoreOutcome(item.name, false, "Couldn't create the file in Downloads")

        return try {
            val copyHash = copyTo(source, resolver.openOutputStream(uri) ?: throw IOException("Can't open the new file"))
            val readBack = resolver.openInputStream(uri)?.use { hashOf(it) }
            if (readBack != copyHash) {
                resolver.delete(uri, null, null)
                return RestoreOutcome(item.name, false, "Read-back hash differed. The copy was removed.")
            }
            val done = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
            resolver.update(uri, done, null, null)
            val finalName = displayNameOf(context, uri) ?: item.name
            RestoreOutcome(
                name = item.name,
                ok = true,
                detail = finalName,
                sha256 = copyHash,
                restoredPath = RELATIVE_PATH + finalName,
                verified = true
            )
        } catch (io: IOException) {
            resolver.delete(uri, null, null)
            RestoreOutcome(item.name, false, io.message ?: "Read or write failed")
        } catch (denied: SecurityException) {
            resolver.delete(uri, null, null)
            RestoreOutcome(item.name, false, "Permission denied for this file")
        }
    }

    /** Writes a text file (the CSV manifest) into the same folder. Returns the saved name or null. */
    fun writeText(context: Context, name: String, mime: String, text: String): String? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, name)
            put(MediaStore.Downloads.MIME_TYPE, mime)
            put(MediaStore.Downloads.RELATIVE_PATH, RELATIVE_PATH)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri: Uri = insertOrNull(resolver, MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return null
        return try {
            resolver.openOutputStream(uri)?.use { it.write(text.toByteArray(Charsets.UTF_8)) }
                ?: throw IOException("Can't open manifest")
            val done = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
            resolver.update(uri, done, null, null)
            displayNameOf(context, uri) ?: name
        } catch (io: IOException) {
            resolver.delete(uri, null, null)
            null
        }
    }

    private fun insertOrNull(
        resolver: android.content.ContentResolver,
        collection: Uri,
        values: ContentValues
    ): Uri? {
        return try {
            resolver.insert(collection, values)
        } catch (denied: RuntimeException) {
            null
        }
    }

    private fun copyTo(source: File, out: OutputStream): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(64 * 1024)
        FileInputStream(source).use { input ->
            out.use { output ->
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    output.write(buffer, 0, read)
                    digest.update(buffer, 0, read)
                }
                output.flush()
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun hashOf(input: InputStream): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(64 * 1024)
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            digest.update(buffer, 0, read)
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun displayNameOf(context: Context, uri: Uri): String? =
        context.contentResolver.query(uri, arrayOf(MediaStore.MediaColumns.DISPLAY_NAME), null, null, null)
            ?.use { c -> if (c.moveToFirst()) c.getString(0) else null }
}
