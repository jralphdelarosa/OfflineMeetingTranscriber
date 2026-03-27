package com.example.meetingtranscriberoffline.domain.uscase.transcription

import android.content.Context
import com.example.meetingtranscriberoffline.data.WhisperTranscriber

/**
 * Created by John Ralph Dela Rosa on 3/24/2026.
 */
class TranscribeAudioUseCase(
    private val transcriber: WhisperTranscriber
) {
    suspend operator fun invoke(
        context: Context,
        audioPath: String
    ): String {

        return transcriber.transcribe(audioPath)
    }
}