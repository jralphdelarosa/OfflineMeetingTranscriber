package com.example.meetingtranscriberoffline.domain.uscase.recorder

/**
 * Created by John Ralph Dela Rosa on 3/24/2026.
 */
class StopRecordingUseCase(
    private val recorder: AudioRecorder
) {
    operator fun invoke(): String? {
        return recorder.stop()
    }
}