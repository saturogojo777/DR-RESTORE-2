package com.drrestore.app.restore

import com.drrestore.app.restore.Restorer.sha256Of
import com.drrestore.app.restore.Restorer.uniqueTarget
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.File

class RestorerTest {

    private lateinit var dir: File

    @Before
    fun setUp() {
        dir = createTempDir("restore-test")
    }

    @After
    fun tearDown() {
        dir.deleteRecursively()
    }

    @Test
    fun sha256MatchesKnownVector() {
        // NIST test vector for "abc".
        val f = File(dir, "abc.txt").apply { writeText("abc") }
        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            sha256Of(f)
        )
    }

    @Test
    fun freeNameIsUsedAsIs() {
        assertEquals("a.jpg", uniqueTarget(dir, "a.jpg").name)
    }

    @Test
    fun clashGetsNumberBeforeExtension() {
        File(dir, "a.jpg").writeText("x")
        assertEquals("a (1).jpg", uniqueTarget(dir, "a.jpg").name)
    }

    @Test
    fun secondClashIncrements() {
        File(dir, "a.jpg").writeText("x")
        File(dir, "a (1).jpg").writeText("y")
        assertEquals("a (2).jpg", uniqueTarget(dir, "a.jpg").name)
    }

    @Test
    fun nameWithoutExtensionGetsSuffix() {
        File(dir, "README").writeText("x")
        assertEquals("README (1)", uniqueTarget(dir, "README").name)
    }
}
