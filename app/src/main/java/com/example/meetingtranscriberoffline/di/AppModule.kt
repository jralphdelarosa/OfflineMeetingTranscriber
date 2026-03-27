package com.example.meetingtranscriberoffline.di

import androidx.room.Room
import com.example.meetingtranscriberoffline.data.WhisperTranscriber
import com.example.meetingtranscriberoffline.data.local.db.AppDatabase
import com.example.meetingtranscriberoffline.data.processing.TextProcessor
import com.example.meetingtranscriberoffline.data.recorder.AndroidAudioRecorder
import com.example.meetingtranscriberoffline.data.repository.MeetingRepositoryImpl
import com.example.meetingtranscriberoffline.domain.repository.MeetingRepository
import com.example.meetingtranscriberoffline.domain.uscase.meeting.GetMeetingByIdUseCase
import com.example.meetingtranscriberoffline.domain.uscase.meeting.GetMeetingsUseCase
import com.example.meetingtranscriberoffline.domain.uscase.meeting.SaveMeetingUseCase
import com.example.meetingtranscriberoffline.domain.uscase.processing.ProcessTranscriptionUseCase
import com.example.meetingtranscriberoffline.domain.uscase.recorder.AudioRecorder
import com.example.meetingtranscriberoffline.domain.uscase.recorder.PauseRecordingUseCase
import com.example.meetingtranscriberoffline.domain.uscase.recorder.ResumeRecordingUseCase
import com.example.meetingtranscriberoffline.domain.uscase.recorder.StartRecordingUseCase
import com.example.meetingtranscriberoffline.domain.uscase.recorder.StopRecordingUseCase
import com.example.meetingtranscriberoffline.domain.uscase.transcription.TranscribeAudioUseCase
import com.example.meetingtranscriberoffline.presentation.home.HomeViewModel
import com.example.meetingtranscriberoffline.presentation.recording.RecordingViewModel
import com.example.meetingtranscriberoffline.presentation.result.ResultViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

/**
 * Created by John Ralph Dela Rosa on 3/24/2026.
 */



val appModule = module {

    // 🔹 Recorder
    single<AudioRecorder> { AndroidAudioRecorder() }

    // 🔹 UseCases
    single { StartRecordingUseCase(get()) }
    single { StopRecordingUseCase(get()) }
    single { PauseRecordingUseCase(get()) }
    single { ResumeRecordingUseCase(get()) }
    single { SaveMeetingUseCase(get()) }
    single { GetMeetingsUseCase(get()) }
    single { GetMeetingByIdUseCase(get()) }

    single {
        Room.databaseBuilder(
            get(),
            AppDatabase::class.java,
            "meeting_db"
        ).build()
    }

    single { get<AppDatabase>().meetingDao() }

    single<MeetingRepository> { MeetingRepositoryImpl(get()) }

    single { WhisperTranscriber(get()).apply { initialize() } }

    single { TextProcessor() }

    factory {
        ProcessTranscriptionUseCase(
            processor = get()
        )
    }

    factory {
        TranscribeAudioUseCase(
            transcriber = get()
        )
    }

    // 🔹 ViewModel
    viewModel {
        RecordingViewModel(
            startRecordingUseCase = get(),
            stopRecordingUseCase = get(),
            pauseRecordingUseCase = get(),
            resumeRecordingUseCase = get(),
            transcribeAudioUseCase = get(),
            processTranscriptionUseCase = get(),
            saveMeetingUseCase = get()
        )
    }

    viewModel {
        HomeViewModel(
            getMeetingsUseCase = get()
        )
    }

    viewModel {
        ResultViewModel(
            getMeetingByIdUseCase = get()
        )
    }
}