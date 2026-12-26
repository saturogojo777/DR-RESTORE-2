package com.drrestore.app.data

/** Human size label, e.g. "2.4 MB" or "940 KB". */
fun formatSize(totalBytes: Long): String =
    if (totalBytes >= 1_000_000) "%.1f MB".format(totalBytes / 1_000_000.0)
    else "${totalBytes / 1000} KB"
