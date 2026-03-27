package com.example.meetingtranscriberoffline.presentation.result

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.meetingtranscriberoffline.presentation.recording.RecordingViewModel
import com.example.meetingtranscriberoffline.presentation.ui.theme.AppColors
import org.koin.androidx.compose.koinViewModel

/**
 * Created by John Ralph Dela Rosa on 3/24/2026.
 */

@Composable
fun ResultScreen(
    onBack: () -> Unit,
    viewModel: ResultViewModel = koinViewModel()
) {
    val meeting by viewModel.meeting.collectAsState()

    // 🔥 Loading state
    val result = meeting ?: run {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.Background),
            contentAlignment = Alignment.Center
        ) {
            Text("Loading...", color = Color.Gray)
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
    ) {

        Spacer(modifier = Modifier.height(12.dp))

        ResultHeader(
            title = result.title.ifBlank { "Meeting Result" },
            onBack = onBack
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {

            // 📄 SUMMARY
            item {
                ExpandableSection("📄", "Summary") {
                    SummaryCard(text = result.summary)
                }
            }

            // ✅ ACTION ITEMS
            item {
                ExpandableSection("✅", "Action Items") {
                    if (result.actionItems.isEmpty()) {
                        EmptyState("No action items found")
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            result.actionItems.forEach {
                                ActionItemCard(title = it)
                            }
                        }
                    }
                }
            }

            // ⭐ DECISIONS
            item {
                ExpandableSection("⭐", "Decisions") {
                    if (result.decisions.isEmpty()) {
                        EmptyState("No decisions identified")
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            result.decisions.forEach {
                                Text("• $it", color = Color.White)
                            }
                        }
                    }
                }
            }

            // 💡 KEY POINTS
            item {
                ExpandableSection("💡", "Key Points") {
                    KeyPointsCard(points = result.keyPoints)
                }
            }

            // 📜 TRANSCRIPT
            item {
                ExpandableSection("🟪", "Transcript") {
                    Text(
                        text = result.transcription,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

// ---------- COMPONENTS ----------

@Composable
fun ResultHeader(
    title: String,
    onBack: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {

        Box(
            modifier = Modifier
                .size(40.dp)
                .background(Color(0xFF1F1F1F), CircleShape)
                .clickable { onBack() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = title,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun SummaryCard(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.Card, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Text(
            text,
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 14.sp
        )
    }
}

@Composable
fun ActionItemCard(title: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.Card, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {

        Row(verticalAlignment = Alignment.CenterVertically) {

            Box(
                modifier = Modifier
                    .size(20.dp)
                    .border(2.dp, Color.Gray, CircleShape)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                title,
                color = Color.White,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun EmptyState(text: String) {
    Text(
        text,
        color = Color.Gray,
        fontSize = 14.sp
    )
}

@Composable
fun KeyPointsCard(points: List<String>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.Card, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        points.forEach {
            Row {
                Text("• ", color = Color(0xFFFF8A3D))
                Text(it, color = Color.White)
            }
        }
    }
}

@Composable
fun ExpandableSection(
    icon: String,
    title: String,
    content: @Composable () -> Unit
) {
    var expanded by remember { mutableStateOf(true) }

    Column {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded },
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(Color(0xFF1F1F1F), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(icon)
            }

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                title,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.weight(1f))

            val rotation by animateFloatAsState(
                targetValue = if (expanded) 180f else 0f,
                label = ""
            )

            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.rotate(rotation)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        AnimatedVisibility(visible = expanded) {
            Column {
                content()
            }
        }
    }
}