package com.drrestore.app.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Global demo-state holder for the UI-first build.
 * Sample content in this file is DEMO DATA — labels and counts shown in the UI
 * come from here and are marked as demo on each screen.
 */
object DemoState {
    /** When true every list renders its list-specific empty state (section 13 preview). */
    var emptyLists by mutableStateOf(false)

    /** When true the results list renders the read-error state (S02 preview). */
    var resultsError by mutableStateOf(false)

    /** Storage access simulation for the Phase-1 UI: 0 = not granted, 1 = denied, 2 = granted. */
    var storageAccessLevel by mutableStateOf(0)
}

object DemoData {

    private fun files(
        tab: ResultTab,
        count: Int,
        prefix: String,
        ext: String,
        dir: String,
        confidences: List<Confidence>,
        groups: List<String>,
        startSizeMb: Double = 1.2
    ): List<RecoveredFile> = (1..count).map { i ->
        val idx = i - 1
        RecoveredFile(
            id = "${tab.name.lowercase()}_$i",
            name = if (i <= 3) listOf(
                "IMG_2025_1204.jpg", "Coast_0042.jpg", "VID_2025_118.mp4"
            )[idx] else "$prefix${(1000 + i * 37) % 9999}.$ext",
            sizeLabel = if (i == 3 && tab == ResultTab.Trash) "14.2 MB"
            else "%.1f MB".format(startSizeMb + idx * 0.6),
            dateLabel = listOf("12 Dec", "10 Dec", "8 Dec", "6 Dec", "2 Dec")[idx % 5],
            pathLabel = dir,
            confidence = confidences[idx % confidences.size],
            source = tab.source,
            isVideo = ext == "mp4" || ext == "mkv" ||
                listOf("IMG_2025_1204.jpg", "Coast_0042.jpg", "VID_2025_118.mp4")
                    .getOrNull(idx) == "VID_2025_118.mp4",
            groupLabel = groups[idx % groups.size]
        )
    }

    val trashFiles: List<RecoveredFile> = files(
        tab = ResultTab.Trash, count = 12, prefix = "IMG_2025_", ext = "jpg",
        dir = "DCIM/Camera",
        confidences = listOf(Confidence.Intact, Confidence.Intact, Confidence.Partial),
        groups = listOf("TODAY", "TODAY", "THIS WEEK")
    )

    val hiddenFiles: List<RecoveredFile> = files(
        tab = ResultTab.Hidden, count = 9, prefix = "IMG_HIDDEN_", ext = "jpg",
        dir = "Pictures/.thumbnails",
        confidences = listOf(Confidence.Intact, Confidence.Partial),
        groups = listOf("TODAY", "THIS WEEK"),
        startSizeMb = 0.9
    )

    val thumbnailFiles: List<RecoveredFile> = files(
        tab = ResultTab.Thumbnail, count = 7, prefix = "thumb_", ext = "webp",
        dir = "DCIM/.thumbnails",
        confidences = listOf(Confidence.ThumbnailOnly, Confidence.ThumbnailOnly, Confidence.Partial),
        groups = listOf("TODAY", "THIS WEEK"),
        startSizeMb = 0.1
    )

    val cacheFiles: List<RecoveredFile> = files(
        tab = ResultTab.Cache, count = 20, prefix = "cache_img_", ext = "jpg",
        dir = "Android/data/cache",
        confidences = listOf(Confidence.ThumbnailOnly, Confidence.Intact, Confidence.Partial),
        groups = listOf("TODAY", "THIS WEEK", "THIS MONTH"),
        startSizeMb = 0.3
    )

    fun filesFor(tab: ResultTab): List<RecoveredFile> = when (tab) {
        ResultTab.Trash -> trashFiles
        ResultTab.Hidden -> hiddenFiles
        ResultTab.Thumbnail -> thumbnailFiles
        ResultTab.Cache -> cacheFiles
    }

    val allFiles: List<RecoveredFile> = trashFiles + hiddenFiles + thumbnailFiles + cacheFiles

    fun fileById(id: String): RecoveredFile? = allFiles.find { it.id == id }

    // ---- WhatsApp observed notification history (demo) ----
    val threads: List<MessageThread> = listOf(
        MessageThread(
            id = "ayesha",
            sender = "Ayesha",
            initials = "A",
            messages = listOf(
                ObservedMessage(
                    id = "m1", sender = "Ayesha", initials = "A",
                    body = "Main 4 baje aa jaungi.",
                    timeLabel = "10:39", confidence = Confidence.Intact,
                    note = "Full observed notification"
                ),
                ObservedMessage(
                    id = "m2", sender = "Ayesha", initials = "A",
                    body = "Kal milte hain...",
                    timeLabel = "10:42", confidence = Confidence.Intact,
                    removedFromNotifications = true,
                    note = "Removed from notifications*"
                )
            )
        ),
        MessageThread(
            id = "family",
            sender = "Family",
            initials = "F",
            messages = listOf(
                ObservedMessage(
                    id = "m3", sender = "Family", initials = "F",
                    body = "Photo bhej di hai",
                    timeLabel = "09:18", confidence = Confidence.Partial,
                    note = "Preview was truncated"
                )
            )
        ),
        MessageThread(
            id = "work",
            sender = "Work group",
            initials = "W",
            messages = listOf(
                ObservedMessage(
                    id = "m4", sender = "Work group", initials = "W",
                    body = "Meeting 3 baje hai",
                    timeLabel = "08:55", confidence = Confidence.Intact,
                    removedFromNotifications = true,
                    note = "Removed from notifications*"
                )
            )
        )
    )

    val allMessages: List<ObservedMessage> = threads.flatMap { it.messages }

    fun threadById(id: String): MessageThread? = threads.find { it.id == id }

    // ---- SMS backup import (demo) ----
    val smsRecords: List<SmsRecord> = listOf(
        SmsRecord("s1", "Ayesha", "12 Dec", "Meeting 3 baje hai", Confidence.Intact),
        SmsRecord("s2", "Home", "11 Dec", "Ghar aa gaya hoon...", Confidence.Partial),
        SmsRecord("s3", "Ayesha", "10 Dec", "Ticket bhej diya hai", Confidence.Intact)
    )
    val smsBackupFileName = "sms_backup.xml"
    val smsBackupMeta = "84 KB · ${smsRecords.size} messages found"

    // ---- File analysis of a recovery export (demo) ----
    val analysisEntries: List<AnalysisEntry> = listOf(
        AnalysisEntry("a1", "IMG_1204.jpg", "2.4 MB · Valid image structure", Confidence.Intact),
        AnalysisEntry("a2", "scan_04.jpg", "840 KB · Missing image tail", Confidence.Partial),
        AnalysisEntry("a3", "thumb_018.webp", "42 KB · 640 × 480", Confidence.ThumbnailOnly)
    )
    val analysisFileName = "recovery_bundle.zip"
    val analysisFileMeta = "18.4 MB · Source labels read from export"

    // ---- Restore history (demo) ----
    val restored: List<RestoredEntry> = listOf(
        RestoredEntry(
            "r1", "IMG_2025_1204.jpg", "2.4 MB",
            "Pictures / DR-RESTORE", "Saved today, 11:02",
            Confidence.Intact, Source.Trash
        )
    )

    fun formatSize(totalBytes: Long): String =
        if (totalBytes >= 1_000_000) "%.1f MB".format(totalBytes / 1_000_000.0)
        else "${totalBytes / 1000} KB"
}
