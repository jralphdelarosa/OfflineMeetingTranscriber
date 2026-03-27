package com.example.meetingtranscriberoffline.data.processing

import com.example.meetingtranscriberoffline.domain.model.ProcessedResult

/**
 * Created by John Ralph Dela Rosa on 3/25/2026.
 */
class TextProcessor {

    fun process(text: String): ProcessedResult {
        val sentences = splitSentences(text)
        if (sentences.isEmpty()) {
            return ProcessedResult(
                summary = "",
                actionItems = emptyList(),
                keyPoints = emptyList(),
                decisions = emptyList()
            )
        }

        val wordFrequency = buildWordFrequency(sentences)

        val scoredSentences: List<Pair<String, Double>> = sentences
            .mapIndexed { index, sentence ->
                val positionBoost = if (index < sentences.size * 0.2) 1.2 else 1.0
                sentence to scoreSentence(sentence, wordFrequency) * positionBoost
            }

        val topIndicesByScore = scoredSentences
            .mapIndexed { i, (_, score) -> i to score }
            .sortedByDescending { it.second }

        // Restore original order after selecting top sentences
        val summary = topIndicesByScore
            .take(3)
            .map { (i, _) -> i }
            .sorted()
            .joinToString(". ") { sentences[it] }

        val keyPoints = topIndicesByScore
            .take(5)
            .map { (i, _) -> sentences[i] }

        val actionItems = sentences.filter { isActionItem(it) }
        val decisions = sentences.filter { isDecision(it) }

        return ProcessedResult(
            summary = summary,
            actionItems = actionItems,
            keyPoints = keyPoints,
            decisions = decisions
        )
    }

    private fun splitSentences(text: String): List<String> {
        // Lookahead preserves the delimiter context; avoids splitting on "Dr.", "U.S.", etc.
        return text.split(Regex("(?<=[.!?])\\s+(?=[A-Z])|\\n"))
            .map { it.trim() }
            .filter { it.length > 10 }
    }

    private fun buildWordFrequency(sentences: List<String>): Map<String, Int> {
        val stopWords = setOf(
            "the", "is", "at", "which", "on", "and", "a", "an",
            "we", "you", "to", "of", "in", "for", "it", "this",
            "that", "with", "are", "be", "as", "from", "by",
            "was", "has", "have", "had", "but", "not", "or",
            "so", "if", "do", "can", "will", "its", "our"
        )
        val freq = mutableMapOf<String, Int>()
        sentences.forEach { sentence ->
            sentence.lowercase()
                .split(Regex("\\W+"))
                .filter { it.isNotBlank() && it !in stopWords }
                .forEach { word -> freq[word] = freq.getOrDefault(word, 0) + 1 }
        }
        return freq
    }

    private fun scoreSentence(sentence: String, freq: Map<String, Int>): Double {
        val stopWords = setOf(
            "the", "is", "at", "which", "on", "and", "a", "an",
            "we", "you", "to", "of", "in", "for", "it", "this",
            "that", "with", "are", "be", "as", "from", "by"
        )
        val contentWords = sentence.lowercase()
            .split(Regex("\\W+"))
            .filter { it.isNotBlank() && it !in stopWords }

        if (contentWords.isEmpty()) return 0.0
        return contentWords.sumOf { freq[it] ?: 0 }.toDouble() / contentWords.size
    }

    private fun isActionItem(sentence: String): Boolean {
        val actionKeywords = listOf(
            "should", "need to", "must", "let's", "assign",
            "follow up", "schedule", "plan", "prepare", "send"
        )
        return actionKeywords.any { sentence.contains(it, ignoreCase = true) }
    }

    private fun isDecision(sentence: String): Boolean {
        val decisionKeywords = listOf(
            "decided", "agreed", "confirmed",
            "finalized", "approved", "we will"
        )
        return decisionKeywords.any { sentence.contains(it, ignoreCase = true) }
    }
}