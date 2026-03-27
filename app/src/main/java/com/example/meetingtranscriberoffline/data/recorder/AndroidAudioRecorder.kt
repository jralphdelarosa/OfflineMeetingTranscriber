package com.example.meetingtranscriberoffline.data.recorder

import android.Manifest
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.annotation.RequiresPermission
import com.example.meetingtranscriberoffline.domain.uscase.recorder.AudioRecorder
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.io.RandomAccessFile

/**
 * Created by John Ralph Dela Rosa on 3/24/2026.
 */
class AndroidAudioRecorder : AudioRecorder {

    private var audioRecord: AudioRecord? = null

    private var currentFilePath: String? = null

    @Volatile
    private var isRecording = false
    private var recordingThread: Thread? = null

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    override fun start(outputFilePath: String) {
        val sampleRate = 16000
        val channelConfig = AudioFormat.CHANNEL_IN_MONO
        val audioFormat = AudioFormat.ENCODING_PCM_16BIT

        val minBufferSize = AudioRecord.getMinBufferSize(
            sampleRate,
            channelConfig,
            audioFormat
        )

        if (minBufferSize <= 0) return

        val bufferSize = minBufferSize * 2

        currentFilePath = outputFilePath

        audioRecord = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            channelConfig,
            audioFormat,
            bufferSize
        )

        if (audioRecord?.state != AudioRecord.STATE_INITIALIZED) {
            audioRecord = null
            return
        }

        audioRecord?.startRecording()
        isRecording = true

        recordingThread = Thread {
            writeAudioDataToFile(outputFilePath, bufferSize)
        }.apply { start() }
    }

    override fun stop(): String? {
        isRecording = false

        recordingThread?.let {
            if (it.isAlive) it.join()
        }

        audioRecord?.stop()
        audioRecord?.release()
        audioRecord = null

        recordingThread = null

        return currentFilePath // ✅ RETURN FILE PATH
    }

    override fun pause() {
        // ❌ Not supported (we'll simulate later)
    }

    override fun resume() {
        // ❌ Not supported (we'll simulate later)
    }

    private fun writeAudioDataToFile(filePath: String, bufferSize: Int) {
        val audioRecord = this.audioRecord ?: return

        val buffer = ByteArray(bufferSize)
        val file = File(filePath)

        FileOutputStream(file).use { outputStream ->

            // 🔥 Write placeholder WAV header first
            writeWavHeader(outputStream, sampleRate = 16000)

            while (isRecording) {
                val read = audioRecord.read(buffer, 0, buffer.size)

                if (read > 0) {
                    outputStream.write(buffer, 0, read)
                } else {
                    // optional: log error
                }
            }
        }

        // 🔥 Fix WAV header with correct sizes
        updateWavHeader(file)
    }

    private fun writeWavHeader(outputStream: OutputStream, sampleRate: Int) {
        val header = ByteArray(44)

        val channels = 1
        val byteRate = sampleRate * channels * 2

        // RIFF/WAVE header
        header[0] = 'R'.code.toByte()
        header[1] = 'I'.code.toByte()
        header[2] = 'F'.code.toByte()
        header[3] = 'F'.code.toByte()

        // total size placeholder
        header[4] = 0
        header[5] = 0
        header[6] = 0
        header[7] = 0

        header[8] = 'W'.code.toByte()
        header[9] = 'A'.code.toByte()
        header[10] = 'V'.code.toByte()
        header[11] = 'E'.code.toByte()

        // fmt chunk
        header[12] = 'f'.code.toByte()
        header[13] = 'm'.code.toByte()
        header[14] = 't'.code.toByte()
        header[15] = ' '.code.toByte()

        header[16] = 16
        header[20] = 1 // PCM
        header[22] = channels.toByte()

        // sample rate
        header[24] = (sampleRate and 0xff).toByte()
        header[25] = ((sampleRate shr 8) and 0xff).toByte()

        // byte rate
        header[28] = (byteRate and 0xff).toByte()
        header[29] = ((byteRate shr 8) and 0xff).toByte()

        header[32] = (channels * 2).toByte() // block align
        header[34] = 16 // bits per sample

        // data chunk
        header[36] = 'd'.code.toByte()
        header[37] = 'a'.code.toByte()
        header[38] = 't'.code.toByte()
        header[39] = 'a'.code.toByte()

        outputStream.write(header, 0, 44)
    }

    private fun updateWavHeader(file: File) {
        val fileSize = file.length().toInt()

        RandomAccessFile(file, "rw").use { raf ->
            // file size - 8
            raf.seek(4)
            raf.write(intToByteArray(fileSize - 8))

            // data chunk size
            raf.seek(40)
            raf.write(intToByteArray(fileSize - 44))
        }
    }

    private fun intToByteArray(value: Int): ByteArray {
        return byteArrayOf(
            (value and 0xff).toByte(),
            ((value shr 8) and 0xff).toByte(),
            ((value shr 16) and 0xff).toByte(),
            ((value shr 24) and 0xff).toByte()
        )
    }
}