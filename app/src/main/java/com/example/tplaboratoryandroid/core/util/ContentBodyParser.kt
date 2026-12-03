package com.example.tplaboratoryandroid.core.util

data class ParsedArticleBody(
    val beforeImages: List<String>,
    val afterImages: List<String>
)

object ContentBodyParser {
    // Matches CMS inline gallery placeholders such as [[RESEARCH_IMAGES]], [[NEWS_IMAGES]], [[ACHIEVEMENT_IMAGES]].
    private val inlineMarkerRegex = Regex("\\[\\[[A-Z0-9_]*IMAGES[A-Z0-9_]*\\]\\]")
    private val paragraphSplitRegex = Regex("\\r?\\n\\s*\\r?\\n")

    fun stripInlineMarkers(rawText: String?): String {
        val text = rawText?.trim().orEmpty()
        if (text.isEmpty()) return ""
        return text
            .replace(inlineMarkerRegex, "")
            .replace(Regex("\\r?\\n{3,}"), "\n\n")
            .trim()
    }

    fun splitForDetailLayout(rawText: String?): ParsedArticleBody {
        val text = rawText?.trim().orEmpty()
        if (text.isEmpty()) return ParsedArticleBody(emptyList(), emptyList())

        val match = inlineMarkerRegex.find(text)
        if (match != null) {
            val beforeRaw = text.substring(0, match.range.first)
            val afterRaw = text.substring(match.range.last + 1).replace(inlineMarkerRegex, "")
            return ParsedArticleBody(
                beforeImages = splitParagraphs(beforeRaw),
                afterImages = splitParagraphs(afterRaw)
            )
        }

        val allParagraphs = splitParagraphs(text)
        return if (allParagraphs.size <= 1) {
            ParsedArticleBody(beforeImages = allParagraphs, afterImages = emptyList())
        } else {
            ParsedArticleBody(
                beforeImages = listOf(allParagraphs.first()),
                afterImages = allParagraphs.drop(1)
            )
        }
    }

    private fun splitParagraphs(segment: String): List<String> =
        segment
            .split(paragraphSplitRegex)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
}
