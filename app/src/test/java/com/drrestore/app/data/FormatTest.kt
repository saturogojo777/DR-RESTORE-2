package com.drrestore.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatTest {

    @Test
    fun smallSizesAreShownInKilobytes() {
        assertEquals("0 KB", formatSize(0L))
        assertEquals("940 KB", formatSize(940_000L))
    }

    @Test
    fun largeSizesAreShownInMegabytes() {
        assertEquals("2.4 MB", formatSize(2_400_000L))
        assertEquals("1.0 MB", formatSize(1_000_000L))
    }
}
