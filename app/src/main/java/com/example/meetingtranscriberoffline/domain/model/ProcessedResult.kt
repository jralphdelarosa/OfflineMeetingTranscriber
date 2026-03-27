package com.example.meetingtranscriberoffline.domain.model

/**
 * Created by John Ralph Dela Rosa on 3/25/2026.
 */
data class ProcessedResult(
    val summary: String,
    val actionItems: List<String>,
    val keyPoints: List<String>,
    val decisions: List<String>
)