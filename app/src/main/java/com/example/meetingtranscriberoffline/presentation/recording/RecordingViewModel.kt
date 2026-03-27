package com.example.meetingtranscriberoffline.presentation.recording

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.meetingtranscriberoffline.data.local.entity.MeetingEntity
import com.example.meetingtranscriberoffline.domain.model.ProcessedResult
import com.example.meetingtranscriberoffline.domain.uscase.meeting.SaveMeetingUseCase
import com.example.meetingtranscriberoffline.domain.uscase.processing.ProcessTranscriptionUseCase
import com.example.meetingtranscriberoffline.domain.uscase.recorder.PauseRecordingUseCase
import com.example.meetingtranscriberoffline.domain.uscase.recorder.ResumeRecordingUseCase
import com.example.meetingtranscriberoffline.domain.uscase.recorder.StartRecordingUseCase
import com.example.meetingtranscriberoffline.domain.uscase.recorder.StopRecordingUseCase
import com.example.meetingtranscriberoffline.domain.uscase.transcription.TranscribeAudioUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

/**
 * Created by John Ralph Dela Rosa on 3/24/2026.
 */
class RecordingViewModel(
    private val startRecordingUseCase: StartRecordingUseCase,
    private val stopRecordingUseCase: StopRecordingUseCase,
    private val pauseRecordingUseCase: PauseRecordingUseCase,
    private val resumeRecordingUseCase: ResumeRecordingUseCase,
    private val transcribeAudioUseCase: TranscribeAudioUseCase,
    private val processTranscriptionUseCase: ProcessTranscriptionUseCase,
    private val saveMeetingUseCase: SaveMeetingUseCase
) : ViewModel() {

    private var currentFilePath: String? = null

    private var startTime = 0L

    private val _elapsedTime = MutableStateFlow(0L)
    val elapsedTime: StateFlow<Long> = _elapsedTime

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused

    private var timerJob: Job? = null

    private var accumulatedTime = 0L

    private val _transcription = MutableStateFlow<String?>(null)
    val transcription: StateFlow<String?> = _transcription

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing

    private val _processed = MutableStateFlow<ProcessedResult?>(null)
    val processed: StateFlow<ProcessedResult?> = _processed

    private val _navigateToResult = MutableSharedFlow<String>()
    val navigateToResult = _navigateToResult.asSharedFlow()

    fun startRecording(context: Context) {
        val file = File(
            context.filesDir,
            "recording_${System.currentTimeMillis()}.wav"
        )
        currentFilePath = file.absolutePath

        startRecordingUseCase(file.absolutePath)

        // 🔥 reset time properly
        accumulatedTime = 0L
        startTime = System.currentTimeMillis()

        startTimer()
    }

    fun togglePause() {
        if (_isPaused.value) {
            // ▶ RESUME
            try {
                resumeRecordingUseCase()

                // restart time tracking
                startTime = System.currentTimeMillis()
                startTimer()

            } catch (e: Exception) {
                e.printStackTrace()
            }
        } else {
            // ⏸ PAUSE
            try {
                pauseRecordingUseCase()

                // 🔥 accumulate elapsed time before pausing
                accumulatedTime += System.currentTimeMillis() - startTime

                timerJob?.cancel()

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        _isPaused.value = !_isPaused.value
    }

    private fun startTimer() {
        timerJob?.cancel()

        timerJob = viewModelScope.launch {
            while (isActive) {
                _elapsedTime.value =
                    accumulatedTime + (System.currentTimeMillis() - startTime)

                delay(1000)
            }
        }
    }

    fun stopRecording(context: Context) {
        val audioPath = stopRecordingUseCase() ?: return // ✅ FIX 1

        viewModelScope.launch {
            _isProcessing.value = true

            try {
                val t1 = System.currentTimeMillis()
                // 🔥 Step 1: Transcribe
                val rawText = transcribeAudioUseCase(
                    context = context,
                    audioPath = audioPath
                )

                val t2 = System.currentTimeMillis()
                Log.d("TIMING", "transcribe took: ${t2 - t1}ms")

                _transcription.value = rawText

                // 🔥 Step 2: Process (NEW)
                val processed = processTranscriptionUseCase(rawText)
                _processed.value = processed

                val t3 = System.currentTimeMillis()
                Log.d("TIMING", "process took: ${t3 - t2}ms")

                val meetingId = System.currentTimeMillis().toString()

                val meeting = MeetingEntity(
                    id = meetingId,
                    duration = _elapsedTime.value,
                    title = "New Meeting",
                    filePath = audioPath,
                    transcription = rawText,
                    summary = processed.summary,
                    actionItems = processed.actionItems,
                    keyPoints = processed.keyPoints,
                    decisions = processed.decisions,
                    createdAt = System.currentTimeMillis()
                )

                saveMeetingUseCase(meeting)

                // 🔥 EMIT navigation event
                _navigateToResult.emit(meetingId)

            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isProcessing.value = false // ✅ always reset
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}