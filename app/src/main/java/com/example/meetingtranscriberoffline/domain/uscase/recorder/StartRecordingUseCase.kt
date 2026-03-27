package com.example.meetingtranscriberoffline.domain.uscase.recorder

/**
 * Created by John Ralph Dela Rosa on 3/24/2026.
 */
class StartRecordingUseCase(
    private val recorder: AudioRecorder
) {
    operator fun invoke(filePath: String) {
        recorder.start(filePath)
    }
}