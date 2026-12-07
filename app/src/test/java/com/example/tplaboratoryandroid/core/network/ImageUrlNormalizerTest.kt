package com.example.tplaboratoryandroid.core.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ImageUrlNormalizerTest {

    @Test
    fun debugRewritesLocalhostAndLoopbackToEmulatorHost() {
        assertEquals(
            "http://10.0.2.2:8000/storage/researches/cover.jpg",
            ImageUrlNormalizer.normalize(
                rawUrl = "http://localhost:8000/storage/researches/cover.jpg",
                isDebug = true,
                apiBaseUrl = "http://10.0.2.2:8000/api/"
            )
        )
        assertEquals(
            "http://10.0.2.2:8000/storage/news/photo.png?v=1",
            ImageUrlNormalizer.normalize(
                rawUrl = "http://127.0.0.1:8000/storage/news/photo.png?v=1",
                isDebug = true,
                apiBaseUrl = "http://10.0.2.2:8000/api/"
            )
        )
    }

    @Test
    fun neverRewritesHttpsOrNonLocalUrlsOrReleaseBuilds() {
        val prodUrl = "https://tplab.example.ac.id/storage/researches/cover.jpg"
        assertEquals(prodUrl, ImageUrlNormalizer.normalize(prodUrl, isDebug = true))
        assertEquals(prodUrl, ImageUrlNormalizer.normalize(prodUrl, isDebug = false))

        val lanUrl = "http://192.168.1.25:8000/storage/researches/cover.jpg"
        assertEquals(lanUrl, ImageUrlNormalizer.normalize(lanUrl, isDebug = true))

        val loopbackUrl = "http://127.0.0.1:8000/storage/researches/cover.jpg"
        assertEquals(loopbackUrl, ImageUrlNormalizer.normalize(loopbackUrl, isDebug = false))
    }

    @Test
    fun resolvesRelativeStoragePathAgainstApiBaseOrigin() {
        assertEquals(
            "http://10.0.2.2:8000/storage/achievements/award.jpg",
            ImageUrlNormalizer.normalize(
                rawUrl = "/storage/achievements/award.jpg",
                isDebug = true,
                apiBaseUrl = "http://10.0.2.2:8000/api/"
            )
        )
        assertNull(ImageUrlNormalizer.normalize("   ", isDebug = true))
    }
}
