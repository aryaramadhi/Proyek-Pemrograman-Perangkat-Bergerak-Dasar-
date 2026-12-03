package com.example.tplaboratoryandroid.core.util

import org.junit.Assert.assertEquals
import org.junit.Test

class ContentBodyParserTest {

    @Test
    fun stripsInlineImageMarkersForCardExcerpts() {
        val raw = "Paragraf pertama.\n\n[[RESEARCH_IMAGES]]\n\nParagraf kedua."
        assertEquals(
            "Paragraf pertama.\n\nParagraf kedua.",
            ContentBodyParser.stripInlineMarkers(raw)
        )
    }

    @Test
    fun splitsBodyAroundInlineGalleryMarkersForDetailView() {
        val raw = "Pembuka 1.\n\nPembuka 2.\n\n[[NEWS_IMAGES]]\n\nPenutup 1."
        val parsed = ContentBodyParser.splitForDetailLayout(raw)
        assertEquals(listOf("Pembuka 1.", "Pembuka 2."), parsed.beforeImages)
        assertEquals(listOf("Penutup 1."), parsed.afterImages)
    }

    @Test
    fun fallsBackToFirstParagraphWhenNoMarkerExists() {
        val raw = "Paragraf A.\n\nParagraf B.\n\nParagraf C."
        val parsed = ContentBodyParser.splitForDetailLayout(raw)
        assertEquals(listOf("Paragraf A."), parsed.beforeImages)
        assertEquals(listOf("Paragraf B.", "Paragraf C."), parsed.afterImages)
    }
}
