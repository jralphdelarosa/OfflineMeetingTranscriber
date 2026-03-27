package com.example.meetingtranscriberoffline.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.util.TimeUtils.formatDuration
import androidx.navigation.NavController
import com.example.meetingtranscriberoffline.data.local.entity.MeetingEntity
import com.example.meetingtranscriberoffline.presentation.result.EmptyState
import com.example.meetingtranscriberoffline.presentation.ui.theme.AppColors
import com.example.meetingtranscriberoffline.presentation.ui.theme.AppShapes
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Created by John Ralph Dela Rosa on 3/23/2026.
 */
@Composable
fun HomeScreen(
    onStartRecording: () -> Unit,
    onMeetingClick: (String) -> Unit
) {

    val vm: HomeViewModel = koinViewModel()
    val meetings by vm.meetings.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {

            Spacer(modifier = Modifier.height(48.dp))

            Text(
                "PRIVATE AI",
                color = AppColors.TextSecondary,
                fontSize = 12.sp,
                letterSpacing = 2.sp
            )

            Text(
                "Mind Vault",
                color = AppColors.TextPrimary,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 🔥 REAL STATS
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                StatCard(
                    meetings.size.toString(),
                    "Meetings",
                    Modifier.weight(1f)
                )

                StatCard(
                    meetings.count {
                        isThisWeek(it.createdAt)
                    }.toString(),
                    "This week",
                    Modifier.weight(1f)
                )

                StatCard(
                    meetings.sumOf { it.actionItems.size }.toString(),
                    "Actions",
                    Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                "RECENT MEETINGS",
                color = AppColors.TextSecondary,
                fontSize = 12.sp,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 120.dp)
            ) {

                if (meetings.isEmpty()) {
                    item {
                        EmptyState("No meetings yet")
                    }
                }

                items(meetings.size) { index ->
                    MeetingItem(
                        meeting = meetings[index],
                        onClick = {
                            onMeetingClick(meetings[index].id)
                        }
                    )
                }
            }
        }

        // Floating pill button
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(20.dp)
                .fillMaxWidth()
                .navigationBarsPadding()
                .background(AppColors.Blue, AppShapes.Pill)
                .clickable { onStartRecording() }
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "🎤 New Recording",
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun StatCard(number: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .height(90.dp)
            .background(AppColors.Card, AppShapes.SmallCard)
            .padding(16.dp)
    ) {
        Text(
            number,
            color = AppColors.TextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            label,
            color = AppColors.TextSecondary,
            fontSize = 12.sp
        )
    }
}

@Composable
fun MeetingItem(
    meeting: MeetingEntity,
    onClick: () -> Unit
    ) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.Card, AppShapes.Card)
            .padding(16.dp)
            .clickable{ onClick() }
    ) {

        Text(
            meeting.title.ifBlank { "Untitled Meeting" },
            color = AppColors.TextPrimary,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            meeting.summary,
            color = AppColors.TextSecondary,
            fontSize = 13.sp,
            maxLines = 2
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                formatDuration(meeting.duration),
                color = AppColors.TextSecondary,
                fontSize = 12.sp
            )

            Text(
                formatDate(meeting.createdAt),
                color = AppColors.TextSecondary,
                fontSize = 12.sp
            )
        }
    }
}

fun formatDuration(ms: Long): String {
    val seconds = (ms / 1000) % 60
    val minutes = (ms / (1000 * 60)) % 60
    val hours = (ms / (1000 * 60 * 60))

    return if (hours > 0)
        "%02d:%02d:%02d".format(hours, minutes, seconds)
    else
        "%02d:%02d".format(minutes, seconds)
}

fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM dd", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

fun isThisWeek(timestamp: Long): Boolean {
    val cal = Calendar.getInstance()
    val nowWeek = cal.get(Calendar.WEEK_OF_YEAR)

    cal.timeInMillis = timestamp
    val itemWeek = cal.get(Calendar.WEEK_OF_YEAR)

    return nowWeek == itemWeek
}
