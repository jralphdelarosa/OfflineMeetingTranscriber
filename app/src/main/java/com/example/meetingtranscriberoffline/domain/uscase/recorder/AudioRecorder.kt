package com.example.meetingtranscriberoffline.domain.uscase.recorder

/**
 * Created by John Ralph Dela Rosa on 3/24/2026.
 */
interface AudioRecorder {

    fun start(outputFilePath: String)

    fun stop(): String?

    fun pause()

    fun resume()
}