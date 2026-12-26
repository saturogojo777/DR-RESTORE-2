package com.drrestore.app.data

/** Groups results for the Recovered list. Pure logic so it can be unit tested. */
object ResultGrouping {

    private val photoExt = setOf("jpg", "jpeg", "png", "webp", "gif", "heic", "bmp", "dng")

    /** Category inside a date group: VIDEOS, PHOTOS, or OTHER FILES. */
    fun category(item: RecoveredFile): String = when {
        item.isVideo -> "VIDEOS"
        item.name.substringAfterLast('.', "").lowercase() in photoExt -> "PHOTOS"
        else -> "OTHER FILES"
    }
}
