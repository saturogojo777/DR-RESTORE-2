package com.drrestore.app.data

/**
 * Confidence = usability of the recovered data.
 * Source = truthful provenance. File sources (trash/hidden/cache/carved) are
 * never forced onto messages or backups; messages use notification, selected
 * records use backup, ordinary picked files use imported.
 */
enum class Confidence(val label: String) {
    Intact("intact"),
    Partial("partial"),
    ThumbnailOnly("thumbnail-only")
}

enum class Source(val label: String, val isFileSource: Boolean) {
    Trash("trash", true),
    Hidden("hidden", true),
    Cache("cache", true),
    Carved("carved", true),
    Notification("notification", false),
    Backup("backup", false),
    Imported("imported", false)
}

/** Thumbnail group holds thumbnail bytes, whose truthful source is `cache`. */
enum class ResultTab(val label: String, val source: Source) {
    Trash("Trash", Source.Trash),
    Hidden("Hidden", Source.Hidden),
    Thumbnail("Thumbnail", Source.Cache),
    Cache("Cache", Source.Cache)
}

data class RecoveredFile(
    val id: String,
    val name: String,
    val sizeLabel: String,
    val dateLabel: String,
    val pathLabel: String,
    val confidence: Confidence,
    val source: Source,
    val isVideo: Boolean = false,
    val groupLabel: String = "TODAY",
    val typeLabel: String? = null
) {
    val metadata: String
        get() = listOfNotNull(sizeLabel, dateLabel, pathLabel, typeLabel).joinToString(" · ")
}

data class ObservedMessage(
    val id: String,
    val sender: String,
    val initials: String,
    val body: String,
    val timeLabel: String,
    val confidence: Confidence,
    val source: Source = Source.Notification,
    val removedFromNotifications: Boolean = false,
    val dayLabel: String = "TODAY",
    val note: String? = null
)

data class MessageThread(
    val id: String,
    val sender: String,
    val initials: String,
    val messages: List<ObservedMessage>
)

data class SmsRecord(
    val id: String,
    val sender: String,
    val dateLabel: String,
    val body: String,
    val confidence: Confidence,
    val source: Source = Source.Backup
)

data class AnalysisEntry(
    val id: String,
    val name: String,
    val metaLabel: String,
    val confidence: Confidence,
    val source: Source = Source.Carved
)

data class RestoredEntry(
    val id: String,
    val name: String,
    val sizeLabel: String,
    val destination: String,
    val whenLabel: String,
    val confidence: Confidence,
    val source: Source,
    /** Short SHA-256 of the restored bytes, for proof the copy matches. Null for demo rows. */
    val hashLabel: String? = null
)
