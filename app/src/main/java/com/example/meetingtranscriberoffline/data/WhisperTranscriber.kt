package com.example.meetingtranscriberoffline.data

import android.content.Context
import android.util.Log
import com.whispercpp.whisper.WhisperContext
import com.whispercpp.whisper.WhisperCpuConfig
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Created by John Ralph Dela Rosa on 3/24/2026.
 */

class WhisperTranscriber(private val context: Context) {

    private var whisperContext: WhisperContext? = null

    fun initialize() {
        val modelPath = copyModelFromAssets()
        whisperContext = WhisperContext.createContextFromFile(modelPath)
    }

    suspend fun transcribe(audioPath: String): String {
        val modelFile = File(context.filesDir, "ggml-tiny.en.bin")
        Log.d("TIMING", "Model size: ${modelFile.length() / 1024 / 1024}MB")

        val t1 = System.currentTimeMillis()

        val samples = readAudioSamples(audioPath)

        Log.d("TIMING", "readAudioSamples took: ${System.currentTimeMillis() - t1}ms")
        val t2 = System.currentTimeMillis()
        val result = whisperContext?.transcribeData(samples, printTimestamp = false) ?: ""
        Log.d("TIMING", "whisperContext.transcribe took: ${System.currentTimeMillis() - t2}ms")

        return result
    }

    private fun copyModelFromAssets(): String {
        val modelName = "ggml-tiny.en.bin"
        val outFile = File(context.filesDir, modelName)
        if (!outFile.exists()) {
            context.assets.open("model/$modelName").use { input ->
                outFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
        }
        return outFile.absolutePath
    }

    private fun readAudioSamples(audioPath: String): FloatArray {
        // Whisper expects 16kHz mono float32 PCM
        val file = File(audioPath)
        val bytes = file.readBytes()
        // Skip WAV header (44 bytes), convert PCM16 → float
        val shorts = ShortArray((bytes.size - 44) / 2)
        ByteBuffer.wrap(bytes, 44, bytes.size - 44)
            .order(ByteOrder.LITTLE_ENDIAN)
            .asShortBuffer()
            .get(shorts)
        return FloatArray(shorts.size) { shorts[it] / 32768.0f }
    }

    suspend fun release() {
        whisperContext?.release()  // ← correct method from WhisperContext
        whisperContext = null
    }
}