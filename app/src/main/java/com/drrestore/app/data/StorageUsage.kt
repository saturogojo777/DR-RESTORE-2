package com.drrestore.app.data

import android.content.Context
import com.drrestore.app.restore.Restorer
import java.io.File

/**
 * Real storage numbers for Settings: restored copies (Download/DR-RESTORE) and
 * this app's own temporary cache. Clearing only touches the app cache.
 */
object StorageUsage {

    data class Usage(val restored: Long, val temporary: Long) {
        val total: Long get() = restored + temporary
    }

    fun measure(context: Context): Usage = Usage(
        restored = sizeOf(Restorer.destinationDir),
        temporary = sizeOf(context.cacheDir)
    )

    fun clearTemporary(context: Context): Usage {
        context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
        return measure(context)
    }

    private fun sizeOf(file: File): Long = when {
        !file.exists() -> 0L
        file.isFile -> file.length()
        else -> file.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }
}
