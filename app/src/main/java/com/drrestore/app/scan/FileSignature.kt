package com.drrestore.app.scan

import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import java.util.Locale

/**
 * What the file's own bytes say about it, independent of its name.
 *  - OK: a known header and (where we check) an end marker.
 *  - TRUNCATED: known header but the end marker is missing from the last 16 KB.
 *    This is a heuristic: it can also happen for valid files with unusual layout.
 *  - HEADER_MISMATCH: the header is a known media type but the extension says another.
 *  - UNKNOWN: no known header, or no check applies.
 */
enum class Integrity(val label: String) {
    OK("header ok"),
    TRUNCATED("end marker missing, possibly truncated"),
    HEADER_MISMATCH("name does not match contents"),
    UNKNOWN("unverified")
}

data class SignatureResult(
    val detectedType: String?,
    val integrity: Integrity
)

/** Magic-byte detection. Reads at most 64 header bytes and a 16 KB tail. */
object FileSignature {

    private const val HEAD_BYTES = 64
    private const val TAIL_BYTES = 16 * 1024

    // Extensions we consider "media names". Only these can trigger a mismatch,
    // so .tmp, .part, .dat or .nomedia never get flagged.
    private val expectedExt: Map<String, Set<String>> = mapOf(
        "JPEG" to setOf("jpg", "jpeg"),
        "PNG" to setOf("png"),
        "GIF" to setOf("gif"),
        "WEBP" to setOf("webp"),
        "BMP" to setOf("bmp"),
        "HEIC" to setOf("heic", "heif", "avif"),
        "PDF" to setOf("pdf"),
        "ZIP" to setOf("zip", "docx", "xlsx", "pptx", "apk"),
        "MP4" to setOf("mp4", "m4v", "mov", "3gp", "m4a"),
        "MP3" to setOf("mp3"),
        "WAV" to setOf("wav"),
        "OGG" to setOf("ogg", "opus"),
        "FLAC" to setOf("flac"),
        "SQLITE" to setOf("db", "sqlite")
    )
    private val mediaExt: Set<String> = expectedExt.values.flatten().toSet()

    /** Returns null when the file cannot be opened. */
    fun inspect(file: File): SignatureResult? {
        return try {
            RandomAccessFile(file, "r").use { raf ->
                val size = raf.length()
                if (size < 4) return SignatureResult(null, Integrity.UNKNOWN)
                val head = ByteArray(minOf(HEAD_BYTES.toLong(), size).toInt())
                raf.seek(0)
                raf.readFully(head)
                val type = detect(head)
                val ext = file.name.lowercase(Locale.ROOT).substringAfterLast('.', "")

                if (type == null) return SignatureResult(null, Integrity.UNKNOWN)

                val mismatch = ext in mediaExt && expectedExt[type]?.contains(ext) != true
                if (mismatch) return SignatureResult(type, Integrity.HEADER_MISMATCH)

                val marker = endMarkerFor(type)
                if (marker == null) return SignatureResult(type, Integrity.OK)

                val tailLen = minOf(TAIL_BYTES.toLong(), size).toInt()
                val tail = ByteArray(tailLen)
                raf.seek(size - tailLen)
                raf.readFully(tail)
                val found = indexOf(tail, marker) >= 0
                SignatureResult(type, if (found) Integrity.OK else Integrity.TRUNCATED)
            }
        } catch (io: IOException) {
            null
        }
    }

    /** Identifies a known family from the first bytes. Null when unknown. */
    fun detect(h: ByteArray): String? {
        fun at(i: Int, vararg b: Int): Boolean =
            h.size >= i + b.size && b.indices.all { h[i + it] == b[it].toByte() }
        fun ascii(i: Int, s: String): Boolean =
            h.size >= i + s.length && s.indices.all { h[i + it] == s[it].code.toByte() }

        return when {
            at(0, 0xFF, 0xD8, 0xFF) -> "JPEG"
            at(0, 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A) -> "PNG"
            ascii(0, "GIF8") -> "GIF"
            ascii(0, "RIFF") && ascii(8, "WEBP") -> "WEBP"
            ascii(0, "RIFF") && ascii(8, "WAVE") -> "WAV"
            ascii(0, "%PDF") -> "PDF"
            at(0, 0x50, 0x4B, 0x03, 0x04) -> "ZIP"
            ascii(4, "ftyp") && isHeicBrand(h) -> "HEIC"
            ascii(4, "ftyp") -> "MP4"
            ascii(0, "ID3") || at(0, 0xFF, 0xFB) || at(0, 0xFF, 0xF3) -> "MP3"
            ascii(0, "OggS") -> "OGG"
            ascii(0, "fLaC") -> "FLAC"
            ascii(0, "SQLite format 3") -> "SQLITE"
            else -> null
        }
    }

    private fun isHeicBrand(h: ByteArray): Boolean {
        if (h.size < 12) return false
        val brand = String(h, 8, 4, Charsets.US_ASCII).lowercase(Locale.ROOT)
        return brand in setOf("heic", "heix", "hevc", "hevx", "mif1", "msf1", "avif", "avis")
    }

    /** End markers that must appear near the end of a complete file. */
    private fun endMarkerFor(type: String): ByteArray? = when (type) {
        "JPEG" -> byteArrayOf(0xFF.toByte(), 0xD9.toByte())
        "PNG" -> "IEND".toByteArray(Charsets.US_ASCII)
        "PDF" -> "%%EOF".toByteArray(Charsets.US_ASCII)
        else -> null
    }

    private fun indexOf(haystack: ByteArray, needle: ByteArray): Int {
        if (needle.isEmpty() || haystack.size < needle.size) return -1
        outer@ for (i in 0..haystack.size - needle.size) {
            for (j in needle.indices) {
                if (haystack[i + j] != needle[j]) continue@outer
            }
            return i
        }
        return -1
    }
}
