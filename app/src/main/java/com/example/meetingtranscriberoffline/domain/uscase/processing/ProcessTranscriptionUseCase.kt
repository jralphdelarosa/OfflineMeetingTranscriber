package com.example.meetingtranscriberoffline.domain.uscase.processing

import com.example.meetingtranscriberoffline.data.processing.TextProcessor
import com.example.meetingtranscriberoffline.domain.model.ProcessedResult

/**
 * Created by John Ralph Dela Rosa on 3/25/2026.
 */
class ProcessTranscriptionUseCase(
    private val processor: TextProcessor
) {
    operator fun invoke(text: String): ProcessedResult {
        return processor.process(text)
    }
}