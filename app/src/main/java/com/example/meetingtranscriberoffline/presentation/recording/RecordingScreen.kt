package com.example.meetingtranscriberoffline.presentation.recording

import android.Manifest
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.meetingtranscriberoffline.presentation.navigation.ProcessingOverlay
import com.example.meetingtranscriberoffline.presentation.ui.theme.AppColors
import com.example.meetingtranscriberoffline.presentation.ui.theme.AppShapes
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel
import kotlin.random.Random

/**
 * Created by John Ralph Dela Rosa on 3/23/2026.
 */
@Composable
fun RecordingScreen(
    viewModel: RecordingViewModel,
    onStopRecording: (String) -> Unit
) {
    val context = LocalContext.current

    val recordRed = Color(0xFFFF4D4D)

    var hasPermission by remember { mutableStateOf(false) }

    val time by viewModel.elapsedTime.collectAsState()

    val isPaused by viewModel.isPaused.collectAsState()

    var started by remember { mutableStateOf(false) }

    val isProcessing by viewModel.isProcessing.collectAsState()

    // 🔥 Navigate when ready
    val processed by viewModel.processed.collectAsState()

    var navigated by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.navigateToResult.collect { meetingId ->
            onStopRecording(meetingId)
        }
    }


    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
    }

    LaunchedEffect(Unit) {
        Log.d("RecordingScreen", "Launching permission request")
        launcher.launch(Manifest.permission.RECORD_AUDIO)
    }

    LaunchedEffect(hasPermission) {
        Log.d("RecordingScreen", "hasPermission changed: $hasPermission")
        if (hasPermission&& !started) {
            Log.d("RecordingScreen", "Starting recording...")
            started = true
            viewModel.startRecording(context)
            Log.d("RecordingScreen", "Recording started successfully")
        } else {
            Log.d("RecordingScreen", "Permission denied, recording not started")
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .statusBarsPadding()
    ) {

        // 🔥 CENTER CONTENT
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Recording pill
            Box(
                modifier = Modifier
                    .background(Color(0xFF2A2A2A), AppShapes.Pill)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    "● RECORDING",
                    color = recordRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Timer (placeholder for now)
            Text(
                formatTime(time),
                color = Color.White,
                fontSize = 72.sp,
                fontWeight = FontWeight.Light
            )

            Spacer(modifier = Modifier.height(20.dp))

            RecordingWaveform(isPaused)

            Spacer(modifier = Modifier.height(40.dp))

            // Listening box
            Box(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(AppColors.Card, AppShapes.Card),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Listening for speech...",
                    color = AppColors.TextSecondary
                )
            }
        }

        // 🔥 BOTTOM CONTROLS
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            // 🔹 Pause
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable {
                    Log.d("RecordingScreen", "Pause/Resume toggled, isPaused was: $isPaused")
                    viewModel.togglePause()
                }
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color(0xFF2A2A2A), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(
                            imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    "Pause",
                    color = AppColors.TextSecondary,
                    fontSize = 12.sp
                )
            }

            // 🔴 Stop button
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(recordRed, CircleShape)
                    .clickable {
                        Log.d("RecordingScreen", "Stop button clicked")
                        viewModel.stopRecording(context)
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .background(Color.White, RoundedCornerShape(6.dp))
                )
            }

            // 🔹 Cancel
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { /* TODO cancel */ }
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color(0xFF2A2A2A), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(18.dp)) {
                        val strokeWidth = 3.dp.toPx()

                        drawLine(
                            color = Color.White,
                            start = Offset(0f, 0f),
                            end = Offset(size.width, size.height),
                            strokeWidth = strokeWidth
                        )

                        val drawLine = drawLine(
                            color = Color.White,
                            start = Offset(size.width, 0f),
                            end = Offset(0f, size.height),
                            strokeWidth = strokeWidth
                        )
                        drawLine
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    "Cancel",
                    color = AppColors.TextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        if (isProcessing) {
            ProcessingOverlay()
        }
    }
}

@Composable
fun RecordingWaveform(isPaused: Boolean) {

    val bars = remember {
        List(5) { Animatable(0.5f) }
    }

    bars.forEachIndexed { index, bar ->

        LaunchedEffect(isPaused) {
            if (isPaused) return@LaunchedEffect

            delay(index * 60L)

            while (!isPaused) {
                val target = Random.nextFloat() * 0.6f + 0.4f

                bar.animateTo(
                    targetValue = target,
                    animationSpec = tween(
                        durationMillis = 280,
                        easing = FastOutSlowInEasing
                    )
                )
            }
        }
    }

    Box(
        modifier = Modifier.height(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            bars.forEach { bar ->
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight(bar.value)
                        .background(
                            Color(0xFFFF4D4D),
                            RoundedCornerShape(2.dp)
                        )
                )
            }
        }
    }
}

fun formatTime(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60

    return String.format("%02d:%02d", minutes, seconds)
}