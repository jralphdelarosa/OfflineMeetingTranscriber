package com.example.meetingtranscriberoffline.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.example.meetingtranscriberoffline.presentation.home.HomeScreen
import com.example.meetingtranscriberoffline.presentation.recording.RecordingScreen
import com.example.meetingtranscriberoffline.presentation.recording.RecordingViewModel
import com.example.meetingtranscriberoffline.presentation.result.ResultScreen
import com.example.meetingtranscriberoffline.presentation.result.ResultViewModel
import com.example.meetingtranscriberoffline.presentation.ui.theme.AppColors
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel

/**
 * Created by John Ralph Dela Rosa on 3/23/2026.
 */

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {

        composable(Screen.Home.route) {
            HomeScreen(
                onStartRecording = {
                    navController.navigate(Screen.Recording.route)
                },
                onMeetingClick = { meetingId ->
                    navController.navigate("result/$meetingId")
                }
            )
        }

        composable(Screen.Recording.route) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Screen.Recording.route)
            }

            val vm: RecordingViewModel = koinViewModel(viewModelStoreOwner = parentEntry)

            RecordingScreen(
                viewModel = vm,
                onStopRecording = { meetingId ->
                    navController.navigate("result/$meetingId") {

                        // 🔥 Remove Recording from back stack
                        popUpTo(Screen.Home.route)

                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = "result/{meetingId}",
            arguments = listOf(navArgument("meetingId") {
                type = NavType.StringType
            })
        ) { backStackEntry ->

            val meetingId = backStackEntry.arguments?.getString("meetingId") ?: ""

            val vm: ResultViewModel = koinViewModel()

            LaunchedEffect(Unit) {
                vm.loadMeeting(meetingId)
            }

            ResultScreen(
                viewModel = vm,
                onBack = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }
    }
}

@Composable
fun ProcessingOverlay() {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f)) // 👈 dim Home
    ) {

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp)
                .fillMaxWidth()
                .background(
                    AppColors.Card,
                    RoundedCornerShape(28.dp)
                )
                .padding(vertical = 32.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Handle
            Box(
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .background(Color.Gray.copy(alpha = 0.5f), RoundedCornerShape(50))
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Glow circle
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                AppColors.Blue.copy(alpha = 0.4f),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("🧠", fontSize = 30.sp)
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                "Analyzing Your Meeting",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                "Generating insights.",
                color = AppColors.TextSecondary,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                InfoChip(icon = "⚙️", text = "On-device AI")
                InfoChip(icon = "🔒", text = "Private")
            }
        }
    }
}

@Composable
fun InfoChip(
    icon: String,
    text: String
) {
    Row(
        modifier = Modifier
            .background(
                color = Color(0xFF1F1F1F),
                shape = RoundedCornerShape(50)
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = icon,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.width(6.dp))

        Text(
            text = text,
            color = AppColors.TextSecondary,
            fontSize = 12.sp
        )
    }
}