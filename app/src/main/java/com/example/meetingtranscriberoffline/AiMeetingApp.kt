package com.example.meetingtranscriberoffline

import android.app.Application
import com.example.meetingtranscriberoffline.data.WhisperTranscriber
import com.example.meetingtranscriberoffline.di.appModule
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

/**
 * Created by John Ralph Dela Rosa on 3/24/2026.
 */
class AiMeetingApp : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@AiMeetingApp)
            modules(appModule)
        }
    }

    override fun onTerminate() {
        super.onTerminate()
        // Release Whisper when app is destroyed
        val transcriber: WhisperTranscriber by inject()
        GlobalScope.launch { transcriber.release() }
    }
}