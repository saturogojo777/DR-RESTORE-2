package com.drrestore.app.scan

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.io.File

class FileSignatureTest {

    private lateinit var dir: File

    @Before
    fun setUp() {
        dir = createTempDir("sig-test")
    }

    @After
    fun tearDown() {
        dir.deleteRecursively()
    }

    private fun write(name: String, bytes: ByteArray): File =
        File(dir, name).apply { writeBytes(bytes) }

    private fun ascii(s: String) = s.toByteArray(Charsets.US_ASCII)

    private val jpegHead = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE0.toByte())
    private val pngHead = byteArrayOf(
        0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
    )

    @Test
    fun completeJpegIsOk() {
        val f = write("photo.jpg", jpegHead + ByteArray(100) + byteArrayOf(0xFF.toByte(), 0xD9.toByte()))
        val r = FileSignature.inspect(f)!!
        assertEquals("JPEG", r.detectedType)
        assertEquals(Integrity.OK, r.integrity)
    }

    @Test
    fun jpegWithoutEndMarkerIsTruncated() {
        val f = write("photo.jpg", jpegHead + ByteArray(5000) { 7 })
        val r = FileSignature.inspect(f)!!
        assertEquals("JPEG", r.detectedType)
        assertEquals(Integrity.TRUNCATED, r.integrity)
    }

    @Test
    fun pngNamedAsJpgIsHeaderMismatch() {
        val f = write("scan.jpg", pngHead + ascii("IEND"))
        val r = FileSignature.inspect(f)!!
        assertEquals("PNG", r.detectedType)
        assertEquals(Integrity.HEADER_MISMATCH, r.integrity)
    }

    @Test
    fun nonMediaExtensionNeverFlagsMismatch() {
        // A ".tmp" name is not a media extension, so a JPEG header there is not a mismatch.
        val f = write("download.tmp", jpegHead + byteArrayOf(0xFF.toByte(), 0xD9.toByte()))
        val r = FileSignature.inspect(f)!!
        assertEquals("JPEG", r.detectedType)
        assertEquals(Integrity.OK, r.integrity)
    }

    @Test
    fun unknownBytesGiveNoType() {
        val f = write("noise.bin", ByteArray(64) { (it * 37).toByte() })
        val r = FileSignature.inspect(f)!!
        assertNull(r.detectedType)
        assertEquals(Integrity.UNKNOWN, r.integrity)
    }

    @Test
    fun tinyFileIsUnknown() {
        val f = write("tiny.jpg", byteArrayOf(1, 2))
        val r = FileSignature.inspect(f)!!
        assertNull(r.detectedType)
    }

    @Test
    fun heicBrandIsDetected() {
        // 4-byte box size, "ftyp", then brand "heic".
        val f = write("IMG.heic", byteArrayOf(0, 0, 0, 24) + ascii("ftyp") + ascii("heic") + ByteArray(8))
        assertEquals("HEIC", FileSignature.inspect(f)!!.detectedType)
    }

    @Test
    fun isoBaseMediaBrandIsMp4() {
        val f = write("clip.mp4", byteArrayOf(0, 0, 0, 24) + ascii("ftyp") + ascii("isom") + ByteArray(8))
        assertEquals("MP4", FileSignature.inspect(f)!!.detectedType)
    }

    @Test
    fun zipContainerIsDetected() {
        val f = write("report.docx", byteArrayOf(0x50, 0x4B, 0x03, 0x04) + ByteArray(40))
        assertEquals("ZIP", FileSignature.inspect(f)!!.detectedType)
    }
}
