package com.drrestore.app.restore

import android.content.Context
import android.os.Environment
import com.drrestore.app.permissions.AccessStatus
import com.drrestore.app.scan.ScanStore
import com.drrestore.app.scan.ScannedFile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException

data class RestoreOutcome(
    val name: String,
    val ok: Boolean,
    val detail: String
)

/**
 * Copies recovered files to a NEW location. Never overwrites and never moves
 * or deletes the original.
 *
 *  - Destination: <shared storage>/Download/DR-RESTORE/
 *  - Collision-safe: "name.jpg" -> "name (1).jpg", "name (2).jpg", ...
 *  - Copy goes to "<name>.part" first; it is renamed only after the byte count
 *    matches the source. A failed or cancelled copy deletes its .part file.
 */
object Restorer {

    val destinationDir: File
        get() = File(Environment.getExternalStorageDirectory(), "Download/DR-RESTORE")

    /**
     * Restores the given ids from the latest REAL scan. Demo ids are rejected
     * with an explicit reason, so demo data is never written to disk.
     */
    suspend fun restoreIds(context: Context, ids: Collection<String>): List<RestoreOutcome> {
        if (!ScanStore.hasRealScan) {
            return listOf(RestoreOutcome("—", false, "Demo items can't be restored. Run a real scan first."))
        }
        if (!AccessStatus.hasAllFiles(context)) {
            return listOf(RestoreOutcome("—", false, "Restore needs All files access."))
        }
        val items = ids.mapNotNull { ScanStore.byId(it) }
        return withContext(Dispatchers.IO) {
            val dir = destinationDir
            if (!dir.exists() && !dir.mkdirs()) {
                return@withContext listOf(
                    RestoreOutcome("—", false, "Couldn't create ${dir.path}")
                )
            }
            items.map { restoreOne(it, dir) }
        }
    }

    /** One short line for the snackbar: counts plus the destination. */
    fun summarize(outcomes: List<RestoreOutcome>): String {
        val ok = outcomes.count { it.ok }
        val failed = outcomes.size - ok
        return if (failed == 0) {
            "Restored $ok item(s) to Download/DR-RESTORE"
        } else {
            "Restored $ok, failed $failed. Nothing was overwritten."
        }
    }

    private suspend fun restoreOne(item: ScannedFile, dir: File): RestoreOutcome {
        val source = item.file
        if (!source.exists() || !source.canRead()) {
            return RestoreOutcome(item.name, false, "Source is no longer readable")
        }
        val target = uniqueTarget(dir, item.name)
        val part = File(dir, target.name + ".part")
        return try {
            copyVerified(source, part)
            if (part.renameTo(target)) {
                RestoreOutcome(item.name, true, target.name)
            } else {
                part.delete()
                RestoreOutcome(item.name, false, "Couldn't finish writing ${target.name}")
            }
        } catch (cancelled: CancellationException) {
            part.delete()
            throw cancelled
        } catch (io: IOException) {
            part.delete()
            RestoreOutcome(item.name, false, io.message ?: "Read or write failed")
        }
    }

    /** Returns a path that does not exist yet: name.ext, name (1).ext, name (2).ext ... */
    fun uniqueTarget(dir: File, name: String): File {
        var candidate = File(dir, name)
        if (!candidate.exists()) return candidate
        val dot = name.lastIndexOf('.')
        val base = if (dot > 0) name.substring(0, dot) else name
        val ext = if (dot > 0) name.substring(dot) else ""
        var n = 1
        while (candidate.exists()) {
            candidate = File(dir, "$base ($n)$ext")
            n++
        }
        return candidate
    }

    private suspend fun copyVerified(source: File, destination: File) {
        val expected = source.length()
        var copied = 0L
        val buffer = ByteArray(64 * 1024)
        FileInputStream(source).use { input ->
            FileOutputStream(destination).use { output ->
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val read = input.read(buffer)
                    if (read < 0) break
                    output.write(buffer, 0, read)
                    copied += read
                }
                output.flush()
                output.fd.sync()
            }
        }
        if (copied != expected || destination.length() != expected) {
            throw IOException("Size mismatch: expected $expected bytes, copied $copied")
        }
    }
}
