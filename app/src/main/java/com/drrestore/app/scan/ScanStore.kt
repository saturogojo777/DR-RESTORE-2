package com.drrestore.app.scan

import android.content.Context
import android.os.Environment
import com.drrestore.app.data.Confidence
import com.drrestore.app.permissions.AccessStatus
import com.drrestore.app.data.formatSize
import com.drrestore.app.data.RecoveredFile
import com.drrestore.app.data.ResultTab
import com.drrestore.app.data.Source
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.text.SimpleDateFormat
import java.util.ArrayDeque
import java.util.Locale

/**
 * One file the scanner found in readable shared storage.
 * Source/confidence are truthful for what the filesystem actually shows:
 *  - trash:  files inside a trash folder or named ".trashed-*"
 *  - hidden: dot-files and files inside dot-folders (outside trash/cache)
 *  - cache:  files inside cache folders
 *  - thumbnail-only: files inside thumbnail folders (never full images)
 * Confidence: intact = readable with bytes; partial = zero bytes present;
 * thumbnail-only = thumbnail file only.
 */
data class ScannedFile(
    val id: String,
    val file: File,
    val name: String,
    val size: Long,
    val lastModified: Long,
    val source: Source,
    val confidence: Confidence,
    val isVideo: Boolean,
    val isThumbnail: Boolean,
    /** From magic bytes, e.g. "JPEG". Null when the header is unknown. */
    val detectedType: String? = null,
    val integrity: Integrity = Integrity.UNKNOWN,
    /** Human label for the detail line, e.g. "JPEG · name does not match". */
    val typeLabel: String? = null,
    /** True when the item came from MediaStore's trash rather than a folder walk. */
    val fromMediaTrash: Boolean = false
)

data class ScanProgress(
    val running: Boolean = false,
    val dirsDone: Int = 0,
    val dirsQueued: Int = 0,
    val filesVisited: Long = 0L,
    val candidates: Int = 0,
    val photos: Int = 0,
    val unreadable: Int = 0,
    val currentPath: String = "",
    /** Honest estimate: finished dirs / (finished + still queued). Not a file count. */
    val fraction: Float = 0f
)

data class ScanResult(
    val files: List<ScannedFile>,
    val limitReached: Boolean,
    val unreadable: Int,
    val filesVisited: Long,
    val finishedAt: Long
)

/** Walks readable shared storage. Needs All files access (or legacy read on Android 10-). */
object ScanEngine {

    private const val MAX_FILES_VISITED = 300_000L
    private const val MAX_DIRS = 30_000
    private const val PROGRESS_EVERY_DIRS = 20

    private val trashDirNames = setOf(".trash", "trash", ".recycle", ".trashed")
    private val cacheDirNames = setOf("cache", ".cache")
    private val thumbDirNames = setOf(".thumbnails", "thumbnails")
    private val videoExt = setOf("mp4", "3gp", "mkv", "mov", "avi", "webm")
    private val imageExt = setOf("jpg", "jpeg", "png", "gif", "webp", "heic", "bmp", "dng")

    val root: File get() = Environment.getExternalStorageDirectory()

    private class DirCtx(
        val dir: File,
        val trash: Boolean,
        val cache: Boolean,
        val thumb: Boolean,
        val hidden: Boolean
    )

    /**
     * Breadth-first walk. Cancellation is checked on every directory, so leaving
     * the Scanning screen stops the walk without committing partial results.
     */
    suspend fun scan(context: Context, onProgress: (ScanProgress) -> Unit): ScanResult {
        val base = root
        val found = ArrayList<ScannedFile>()
        // Absolute paths already added, so MediaStore trash and the folder walk never double-count.
        val seenPaths = HashSet<String>()
        for (row in MediaTrash.rows(context)) {
            val f = File(row.path)
            if (!f.isFile || !f.canRead()) continue
            if (!seenPaths.add(f.absolutePath)) continue
            val item = describe(f, Source.Trash, isThumb = false, index = found.size)
                .copy(fromMediaTrash = true, lastModified = if (row.modifiedMillis > 0) row.modifiedMillis else f.lastModified())
            found.add(item)
        }
        // Gallery: normal photos and videos from MediaStore. Works on both flavors
        // with media read access, or with All files access.
        if (AccessStatus.hasMediaRead(context) || AccessStatus.hasAllFiles(context)) {
            for (row in MediaGallery.rows(context)) {
                val f = File(row.path)
                if (!f.isFile || !f.canRead()) continue
                if (!seenPaths.add(f.absolutePath)) continue
                found.add(
                    describe(f, Source.Gallery, isThumb = false, index = found.size, verify = false)
                        .copy(lastModified = if (row.modifiedMillis > 0) row.modifiedMillis else f.lastModified())
                )
            }
        }
        val queue = ArrayDeque<DirCtx>()
        // Play edition: no folder walk (All-files access is not requested). Only MediaStore trash above.
        if (AccessStatus.allFilesSupported) {
            queue.add(DirCtx(base, trash = false, cache = false, thumb = false, hidden = false))
        }

        var dirsDone = 0
        var visited = 0L
        var unreadable = 0
        var photos = 0
        var limit = false
        var currentPath = base.absolutePath

        while (queue.isNotEmpty()) {
            currentCoroutineContext().ensureActive()
            val ctx = queue.removeFirst()
            dirsDone++
            currentPath = ctx.dir.absolutePath
            val children = ctx.dir.listFiles()
            if (children == null) {
                unreadable++
            } else {
                for (child in children) {
                    currentCoroutineContext().ensureActive()
                    visited++
                    if (child.isDirectory) {
                        if (java.nio.file.Files.isSymbolicLink(child.toPath())) continue
                        val rel = child.relativeTo(base).path
                        // App-private data is not readable on modern Android; skip it.
                        if (rel == "Android/data" || rel == "Android/obb") continue
                        if (dirsDone + queue.size >= MAX_DIRS) {
                            limit = true
                            continue
                        }
                        val lower = child.name.lowercase(Locale.ROOT)
                        queue.add(
                            DirCtx(
                                dir = child,
                                trash = ctx.trash || lower in trashDirNames || lower.startsWith(".trashed-"),
                                cache = ctx.cache || lower in cacheDirNames,
                                thumb = ctx.thumb || lower in thumbDirNames,
                                hidden = ctx.hidden || child.name.startsWith(".")
                            )
                        )
                    } else {
                        if (!seenPaths.add(child.absolutePath)) continue
                        val item = classify(child, ctx, found.size) ?: continue
                        if (!child.canRead()) {
                            unreadable++
                            continue
                        }
                        if (item.isVideo || isImage(child.name)) photos++
                        found.add(item)
                    }
                }
            }

            if (dirsDone % PROGRESS_EVERY_DIRS == 0) {
                onProgress(
                    ScanProgress(
                        running = true,
                        dirsDone = dirsDone,
                        dirsQueued = queue.size,
                        filesVisited = visited,
                        candidates = found.size,
                        photos = photos,
                        unreadable = unreadable,
                        currentPath = shortPath(currentPath),
                        fraction = dirsDone.toFloat() / (dirsDone + queue.size).coerceAtLeast(1)
                    )
                )
            }
            if (visited >= MAX_FILES_VISITED) {
                limit = true
                break
            }
        }

        val sorted = found.sortedByDescending { it.lastModified }
            .mapIndexed { index, item -> item.copy(id = "scan_$index") }
        onProgress(
            ScanProgress(
                running = false,
                dirsDone = dirsDone,
                dirsQueued = 0,
                filesVisited = visited,
                candidates = sorted.size,
                photos = photos,
                unreadable = unreadable,
                currentPath = "",
                fraction = 1f
            )
        )
        return ScanResult(
            files = sorted,
            limitReached = limit,
            unreadable = unreadable,
            filesVisited = visited,
            finishedAt = System.currentTimeMillis()
        )
    }

    private fun classify(file: File, ctx: DirCtx, index: Int): ScannedFile? {
        val lname = file.name.lowercase(Locale.ROOT)
        if (lname == ".nomedia") return null
        val isThumb = ctx.thumb || lname.startsWith(".thumbdata")
        val isTrash = !isThumb && (ctx.trash || lname.startsWith(".trashed-"))
        val source: Source = when {
            isThumb -> Source.Cache
            isTrash -> Source.Trash
            ctx.cache -> Source.Cache
            ctx.hidden || lname.startsWith(".") -> Source.Hidden
            else -> return null
        }
        return describe(file, source, isThumb, index)
    }

    /**
     * Builds the item and reads its header and end marker. Thumbnails skip the
     * signature check: they are already labeled thumbnail-only.
     */
    private fun describe(
        file: File,
        source: Source,
        isThumb: Boolean,
        index: Int,
        verify: Boolean = true
    ): ScannedFile {
        val size = file.length()
        // Gallery files are not verified byte-by-byte (cheap listing); only size is checked.
        val sig = if (verify && !isThumb && size > 0L) FileSignature.inspect(file) else null
        val truncated = sig?.integrity == Integrity.TRUNCATED
        val confidence = when {
            isThumb -> Confidence.ThumbnailOnly
            size == 0L || truncated -> Confidence.Partial
            else -> Confidence.Intact
        }
        val ext = file.name.lowercase(Locale.ROOT).substringAfterLast('.', "")
        val typeLabel = sig?.detectedType?.let { type ->
            buildList {
                add(type)
                if (sig?.integrity == Integrity.HEADER_MISMATCH) add("name does not match contents")
                if (truncated) add("end marker missing")
            }.joinToString(" · ")
        }
        return ScannedFile(
            id = "pending_$index",
            file = file,
            name = file.name,
            size = size,
            lastModified = file.lastModified(),
            source = source,
            confidence = confidence,
            isVideo = ext in videoExt,
            isThumbnail = isThumb,
            detectedType = sig?.detectedType,
            integrity = sig?.integrity ?: Integrity.UNKNOWN,
            typeLabel = typeLabel
        )
    }

    private fun isImage(name: String): Boolean =
        name.lowercase(Locale.ROOT).substringAfterLast('.', "") in imageExt

    private fun shortPath(absolute: String): String {
        val prefix = root.absolutePath
        return if (absolute.startsWith(prefix)) {
            "Internal" + absolute.removePrefix(prefix).ifBlank { "/" }
        } else {
            absolute
        }
    }
}

/**
 * In-memory holder of the latest real scan. Results read from here. Nothing is
 * shown until a scan has run.
 */
object ScanStore {

    private val progressFlow = MutableStateFlow(ScanProgress())
    val progress: StateFlow<ScanProgress> = progressFlow.asStateFlow()

    @Volatile
    var latest: ScanResult? = null
        private set

    val hasRealScan: Boolean get() = latest != null

    fun publishProgress(p: ScanProgress) {
        progressFlow.value = p
    }

    fun commit(result: ScanResult) {
        latest = result
    }

    fun byId(id: String): ScannedFile? = latest?.files?.firstOrNull { it.id == id }

    /** "d MMM, HH:mm" of the last committed real scan, or null if none. */
    fun lastScanLabel(): String? = latest?.let {
        SimpleDateFormat("d MMM, HH:mm", Locale.ENGLISH).format(it.finishedAt)
    }

    fun recoveredById(id: String): RecoveredFile? = byId(id)?.toRecovered()

    /** Results for a tab from the last real scan. Empty when no scan has run. */
    fun visibleFiles(tab: ResultTab): List<RecoveredFile> {
        val real = latest ?: return emptyList()
        return real.files.filter { matches(it, tab) }.map { it.toRecovered() }
    }

    /** Total candidate count from the last real scan; 0 when no scan has run. */
    fun totalCount(): Int = latest?.files?.size ?: 0

    private fun matches(item: ScannedFile, tab: ResultTab): Boolean = when (tab) {
        ResultTab.Trash -> item.source == Source.Trash
        ResultTab.Hidden -> item.source == Source.Hidden
        ResultTab.Thumbnail -> item.isThumbnail
        ResultTab.Cache -> item.source == Source.Cache && !item.isThumbnail
        ResultTab.Gallery -> item.source == Source.Gallery
    }

    private fun ScannedFile.toRecovered(): RecoveredFile {
        val day = 24L * 60L * 60L * 1000L
        val isToday = System.currentTimeMillis() - lastModified < day
        val parent = file.parentFile?.absolutePath.orEmpty()
        val prefix = Environment.getExternalStorageDirectory().absolutePath
        val path = if (parent.startsWith(prefix)) {
            "Internal" + parent.removePrefix(prefix).ifBlank { "/" }
        } else {
            parent
        }
        return RecoveredFile(
            id = id,
            name = name,
            sizeLabel = formatSize(size),
            dateLabel = SimpleDateFormat("d MMM, HH:mm", Locale.ENGLISH).format(lastModified),
            pathLabel = path,
            confidence = confidence,
            source = source,
            isVideo = isVideo,
            groupLabel = if (isToday) "TODAY" else "EARLIER",
            typeLabel = typeLabel
        )
    }
}
