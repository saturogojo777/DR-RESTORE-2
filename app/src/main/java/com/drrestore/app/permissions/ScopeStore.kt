package com.drrestore.app.permissions

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

/**
 * The "limited path": folders the user explicitly picked with the system
 * folder picker (SAF tree URIs). Folder grants are persisted, so they survive
 * app restarts; the user can revoke them in system Settings at any time.
 *
 * Photos picked with the photo picker are NOT persisted. Android only grants
 * temporary read access for those, so we keep only a session count.
 */
object ScopeStore {

    private const val PREFS = "dr_restore_scope"
    private const val KEY_FOLDERS = "folder_tree_uris"

    /** Photos/videos picked this app session (count only, no URIs kept). */
    var sessionPickedMedia by mutableIntStateOf(0)
        private set

    fun recordMediaPicks(count: Int) {
        sessionPickedMedia += count
    }

    fun folders(context: Context): List<Uri> =
        prefs(context)
            .getStringSet(KEY_FOLDERS, emptySet())
            .orEmpty()
            .map { Uri.parse(it) }
            .sortedBy { it.toString() }

    /**
     * Persists read access to a folder returned by OpenDocumentTree.
     * Returns false if the provider refused a persistable grant.
     */
    fun addFolder(context: Context, uri: Uri): Boolean {
        return try {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            val updated = prefs(context)
                .getStringSet(KEY_FOLDERS, emptySet())
                .orEmpty()
                .toMutableSet()
            updated.add(uri.toString())
            prefs(context).edit().putStringSet(KEY_FOLDERS, updated).apply()
            true
        } catch (ignored: SecurityException) {
            false
        } catch (ignored: IllegalArgumentException) {
            false
        }
    }

    /** Human-readable folder label from a SAF tree URI, e.g. "Download". */
    fun folderLabel(uri: Uri): String {
        val raw = Uri.decode(uri.lastPathSegment.orEmpty())
        val afterColon = raw.substringAfter(':', raw)
        return afterColon.ifBlank { "Selected folder" }
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
