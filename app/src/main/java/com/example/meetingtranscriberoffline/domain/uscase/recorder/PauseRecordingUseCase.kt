package com.example.meetingtranscriberoffline.domain.uscase.recorder

/**
 * Created by John Ralph Dela Rosa on 3/24/2026.
 */
class PauseRecordingUseCase(
    private val recorder: AudioRecorder
) {
    operator fun invoke() {
        recorder.pause()
    }
}