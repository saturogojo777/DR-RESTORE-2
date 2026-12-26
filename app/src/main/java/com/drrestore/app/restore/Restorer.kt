package com.drrestore.app.restore

import android.content.Context
import android.os.Environment
import android.os.StatFs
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
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

data class RestoreOutcome(
    val name: String,
    val ok: Boolean,
    val detail: String,
    val sha256: String? = null,
    val restoredPath: String? = null,
    /** True only after the destination file was read back and its SHA-256 matched. */
    val verified: Boolean = false
)

/**
 * Copies recovered files to a NEW location. Never overwrites and never moves
 * or deletes the original.
 *
 *  - Destination: <shared storage>/Download/DR-RESTORE/
 *  - Free space is checked first (size + 5% margin).
 *  - Collision-safe: "name.jpg" -> "name (1).jpg", "name (2).jpg", ...
 *  - Copy goes to "<name>.part", is checked by size, then renamed. A failed or
 *    cancelled copy deletes its .part file.
 *  - SHA-256 of the copied bytes is recorded in the history and the manifest.
 *  - Each run writes manifest-<UTC time>.csv next to the restored files.
 */
object Restorer {

    val destinationDir: File
        get() = File(Environment.getExternalStorageDirectory(), "Download/DR-RESTORE")

    /**
     * Restores the given ids from the latest REAL scan. Demo ids are rejected
     * with an explicit reason, so demo data is never written to disk.
     */
    suspend fun restoreIds(
        context: Context,
        ids: Collection<String>,
        onProgress: (done: Int, total: Int) -> Unit = { _, _ -> }
    ): List<RestoreOutcome> {
        RestoreHistory.init(context)
        if (!ScanStore.hasRealScan) {
            return listOf(RestoreOutcome("—", false, "Demo items can't be restored. Run a real scan first."))
        }
        if (AccessStatus.allFilesSupported && !AccessStatus.hasAllFiles(context)) {
            return listOf(RestoreOutcome("—", false, "Restore needs All files access."))
        }
        val items = ids.mapNotNull { ScanStore.byId(it) }
        if (items.isEmpty()) {
            return listOf(RestoreOutcome("—", false, "Nothing selected."))
        }
        if (!AccessStatus.allFilesSupported) {
            return withContext(Dispatchers.IO) { runPlay(context, items, onProgress) }
        }
        return withContext(Dispatchers.IO) {
            val dir = destinationDir
            if (!dir.exists() && !dir.mkdirs()) {
                return@withContext listOf(RestoreOutcome("—", false, "Couldn't create ${dir.path}"))
            }
            val needed = items.sumOf { it.size }
            val free = runCatching { StatFs(dir.path).availableBytes }.getOrDefault(Long.MAX_VALUE)
            if (free < needed + needed / 20) {
                return@withContext listOf(
                    RestoreOutcome("—", false, "Not enough free space. Select fewer files.")
                )
            }

            val runStarted = System.currentTimeMillis()
            val done = ArrayList<Pair<ScannedFile, RestoreOutcome>>()
            try {
                for (item in items) {
                    currentCoroutineContext().ensureActive()
                    done += item to restoreOne(item, dir)
                    onProgress(done.size, items.size)
                }
            } finally {
                // Runs on cancel too, so files already copied are still in the history.
                saveRun(context, dir, runStarted, done)
            }
            done.map { it.second }
        }
    }

    /** One short line for the snackbar: counts plus the destination. */
    fun summarize(outcomes: List<RestoreOutcome>): String {
        val ok = outcomes.count { it.ok }
        val failed = outcomes.size - ok
        return if (failed == 0) {
            "Restored $ok item(s) to Download/DR-RESTORE. SHA-256 recorded."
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
            val sha = copyVerified(source, part)
            if (item.lastModified > 0) part.setLastModified(item.lastModified)
            if (part.renameTo(target)) {
                // Second hash: read the finished file back and compare (two-hash protocol).
                if (sha256Of(target) == sha) {
                    RestoreOutcome(item.name, true, target.name, sha, target.absolutePath, verified = true)
                } else {
                    // Our own copy is wrong, so removing it is safe. The original is never touched.
                    target.delete()
                    RestoreOutcome(item.name, false, "Read-back hash differed. The copy was removed.")
                }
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

    /** SHA-256 of a whole file as lowercase hex. Streams, so large files are fine. */
    fun sha256Of(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(64 * 1024)
        FileInputStream(file).use { input ->
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    /** Copies, checks the byte count, and returns the SHA-256 of the bytes written. */
    private suspend fun copyVerified(source: File, destination: File): String {
        val expected = source.length()
        var copied = 0L
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(64 * 1024)
        FileInputStream(source).use { input ->
            FileOutputStream(destination).use { output ->
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val read = input.read(buffer)
                    if (read < 0) break
                    output.write(buffer, 0, read)
                    digest.update(buffer, 0, read)
                    copied += read
                }
                output.flush()
                output.fd.sync()
            }
        }
        if (copied != expected || destination.length() != expected) {
            throw IOException("Size mismatch: expected $expected bytes, copied $copied")
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    /** Play edition: copies through MediaStore Downloads. No File path is written. */
    private suspend fun runPlay(
        context: Context,
        items: List<ScannedFile>,
        onProgress: (done: Int, total: Int) -> Unit
    ): List<RestoreOutcome> {
        val runStarted = System.currentTimeMillis()
        val done = ArrayList<Pair<ScannedFile, RestoreOutcome>>()
        try {
            for (item in items) {
                currentCoroutineContext().ensureActive()
                done += item to PlayRestore.restore(context, item)
                onProgress(done.size, items.size)
            }
        } finally {
            saveRun(context, null, runStarted, done)
        }
        return done.map { it.second }
    }

    private fun saveRun(
        context: Context,
        dir: File?,
        runStarted: Long,
        done: List<Pair<ScannedFile, RestoreOutcome>>
    ) {
        if (done.isEmpty()) return
        val now = System.currentTimeMillis()
        val records = done.map { (item, outcome) ->
            RestoreHistory.Record(
                id = UUID.randomUUID().toString(),
                name = item.name,
                restoredName = outcome.restoredPath?.let { File(it).name }.orEmpty(),
                sizeBytes = item.size,
                source = item.source.label,
                confidence = item.confidence.label,
                sha256 = outcome.sha256,
                verified = outcome.verified,
                destination = "Download/DR-RESTORE",
                originalPath = item.file.absolutePath,
                whenMillis = now,
                ok = outcome.ok,
                detail = outcome.detail
            )
        }
        RestoreHistory.append(records)
        // Best effort: a failed manifest must not hide the restore result.
        runCatching {
            val (name, text) = buildManifest(runStarted, records)
            if (dir != null) {
                writeManifestFile(dir, name, text)
            } else {
                PlayRestore.writeText(context, name, "text/csv", text)
            }
        }
    }

    /** File name and CSV text for one run. Same columns in both editions. */
    private fun buildManifest(runStarted: Long, records: List<RestoreHistory.Record>): Pair<String, String> {
        val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.ENGLISH)
            .apply { timeZone = TimeZone.getTimeZone("UTC") }
            .format(Date(runStarted))
        val iso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ENGLISH)
            .apply { timeZone = TimeZone.getTimeZone("UTC") }
        val sb = StringBuilder()
        sb.append("utc_time,status,original_name,restored_name,source,confidence,size_bytes,sha256,verified,original_path,detail\n")
        records.forEach { r ->
            val row = listOf(
                iso.format(Date(r.whenMillis)),
                if (r.ok) "restored" else "failed",
                r.name,
                r.restoredName,
                r.source,
                r.confidence,
                r.sizeBytes.toString(),
                r.sha256.orEmpty(),
                if (r.verified) "yes" else "no",
                r.originalPath,
                r.detail
            )
            sb.append(row.joinToString(",") { csv(it) }).append('\n')
        }
        return ("manifest-$stamp.csv" to sb.toString())
    }

    /** Sideload edition: writes next to the restored files. Never overwrites an earlier manifest. */
    private fun writeManifestFile(dir: File, name: String, text: String) {
        var out = File(dir, name)
        var n = 2
        while (out.exists()) {
            out = File(dir, name.removeSuffix(".csv") + "-$n.csv")
            n++
        }
        out.writeText(text)
    }

    private fun csv(value: String): String = "\"" + value.replace("\"", "\"\"") + "\""
}
