package com.drrestore.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ResultGroupingTest {

    private fun item(name: String, isVideo: Boolean = false) = RecoveredFile(
        id = name,
        name = name,
        sizeLabel = "1 KB",
        dateLabel = "d",
        pathLabel = "p",
        confidence = Confidence.Intact,
        source = Source.Gallery,
        isVideo = isVideo
    )

    @Test
    fun videosAreGroupedAsVideos() {
        assertEquals("VIDEOS", ResultGrouping.category(item("clip.mp4", isVideo = true)))
    }

    @Test
    fun imageExtensionsAreGroupedAsPhotosCaseInsensitively() {
        assertEquals("PHOTOS", ResultGrouping.category(item("IMG_1.JPG")))
        assertEquals("PHOTOS", ResultGrouping.category(item("pic.heic")))
    }

    @Test
    fun everythingElseIsOtherFiles() {
        assertEquals("OTHER FILES", ResultGrouping.category(item("notes.pdf")))
        assertEquals("OTHER FILES", ResultGrouping.category(item("noextension")))
    }
}
